// S73 on-device Bonsai viability spike — THROWAWAY JNI wrapper over mainline llama.cpp.
// One job: run the v4 opener scaffold (system + user) through Bonsai-4B-Q1_0 on CPU and
// report the text + prompt/gen token counts + timings, matching the host-side sampler
// (tune_opener.py: temp 0.5, top_p 0.9, top_k 20, min_p 0, --jinja chat template).
//
// Modeled on llama.cpp/examples/simple/simple.cpp (batch_get_one idiom) + the llama.android
// example (backend-DL init). No streaming, no context-shift — the opener fits 4096 ctx.

#include <jni.h>
#include <android/log.h>
#include <string>
#include <vector>

#include "llama.h"
#include "ggml-backend.h"
#include "common.h"
#include "chat.h"
#include "sampling.h"

#define TAG "WendLlama"
#define LOGi(...) __android_log_print(ANDROID_LOG_INFO,  TAG, __VA_ARGS__)
#define LOGe(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

static llama_model              * g_model = nullptr;
static common_chat_templates_ptr  g_templates;

// last-run stats, read back via nativeLastStats()
static int    g_prompt_tokens = 0;
static double g_prompt_ms     = 0;
static int    g_gen_tokens    = 0;
static double g_gen_ms        = 0;

static void android_log_cb(ggml_log_level level, const char * text, void * /*user*/) {
    int prio = level == GGML_LOG_LEVEL_ERROR ? ANDROID_LOG_ERROR
             : level == GGML_LOG_LEVEL_WARN  ? ANDROID_LOG_WARN  : ANDROID_LOG_INFO;
    __android_log_print(prio, TAG, "%s", text);
}

extern "C" JNIEXPORT void JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeInit(JNIEnv * env, jobject, jstring jBackendDir) {
    llama_log_set(android_log_cb, nullptr);
    const char * dir = env->GetStringUTFChars(jBackendDir, nullptr);
    LOGi("loading backends from %s", dir);
    ggml_backend_load_all_from_path(dir);   // registers the runtime-selected CPU variant
    env->ReleaseStringUTFChars(jBackendDir, dir);
    llama_backend_init();
    LOGi("backend initialised");
}

extern "C" JNIEXPORT jint JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeLoadModel(JNIEnv * env, jobject, jstring jPath, jint nGpuLayers) {
    const char * path = env->GetStringUTFChars(jPath, nullptr);
    llama_model_params mp = llama_model_default_params();
    mp.n_gpu_layers = nGpuLayers;   // 0 = CPU-only; 99 = offload all layers to the GPU (OpenCL) tier
    LOGi("loading model %s (n_gpu_layers=%d)", path, nGpuLayers);
    g_model = llama_model_load_from_file(path, mp);
    env->ReleaseStringUTFChars(jPath, path);
    if (!g_model) { LOGe("model load FAILED"); return 1; }
    g_templates = common_chat_templates_init(g_model, "");
    LOGi("model loaded ok");
    return 0;
}

extern "C" JNIEXPORT void JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeFreeModel(JNIEnv * /*env*/, jobject) {
    g_templates.reset();
    if (g_model) { llama_model_free(g_model); g_model = nullptr; }
    LOGi("model freed");
}

// Lists the ggml devices registered after nativeInit — lets the runner report the tier
// ("CPU" vs "GPUOpenCL Adreno ...") and decide GPU-first vs CPU-fallback. Format: "name (type);…".
extern "C" JNIEXPORT jstring JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeBackendInfo(JNIEnv * env, jobject) {
    std::string out;
    for (size_t i = 0; i < ggml_backend_dev_count(); i++) {
        ggml_backend_dev_t dev = ggml_backend_dev_get(i);
        enum ggml_backend_dev_type t = ggml_backend_dev_type(dev);
        const char * tn = t == GGML_BACKEND_DEVICE_TYPE_GPU ? "GPU"
                        : t == GGML_BACKEND_DEVICE_TYPE_ACCEL ? "ACCEL" : "CPU";
        if (!out.empty()) out += ";";
        out += std::string(ggml_backend_dev_name(dev)) + " (" + tn + ")";
    }
    return env->NewStringUTF(out.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeGenerate(
        JNIEnv * env, jobject,
        jstring jSystem, jstring jUser,
        jfloat temp, jfloat topP, jint topK, jfloat minP,
        jint maxTokens, jint nThreads, jint seed) {

    if (!g_model) return env->NewStringUTF("__ERROR__ model not loaded");

    const char * sysc = env->GetStringUTFChars(jSystem, nullptr);
    const char * usrc = env->GetStringUTFChars(jUser, nullptr);
    std::string system_prompt = sysc ? sysc : "";
    std::string user_prompt   = usrc ? usrc : "";
    env->ReleaseStringUTFChars(jSystem, sysc);
    env->ReleaseStringUTFChars(jUser, usrc);

    // --- build the prompt via the model's jinja chat template (matches --jinja host-side) ---
    common_chat_templates_inputs tin;
    tin.use_jinja = true;
    tin.add_generation_prompt = true;
    tin.enable_thinking = false;
    common_chat_msg m_sys; m_sys.role = "system"; m_sys.content = system_prompt;
    common_chat_msg m_usr; m_usr.role = "user";   m_usr.content = user_prompt;
    tin.messages = { m_sys, m_usr };
    std::string prompt = common_chat_templates_apply(g_templates.get(), tin).prompt;

    // --- context (4096, matches host -c 4096) ---
    llama_context_params cp = llama_context_default_params();
    cp.n_ctx           = 4096;
    // S89 — n_batch MUST equal n_ctx, and 2048 was a live crash, not a tuning choice. The prefill
    // below submits the entire prompt as ONE `llama_batch_get_one` with no chunking, so n_batch is a
    // hard ceiling on prompt length; exceed it and llama.cpp calls GGML_ABORT inside
    // llama_context::decode, which SIGABRTs the whole process. It killed a batch run on
    // Edmonton/South Central — 18 unusually long Wikivoyage listings plus the near-pin block —
    // after 3 of 10 anchors. Prompts were ~1,300 tokens when this was written and are 1,600–2,000+
    // now that pins are fed, so the ceiling moved under the feed rather than the feed growing wildly.
    cp.n_batch         = 4096;
    cp.n_threads       = nThreads;
    cp.n_threads_batch = nThreads;
    // S73 optimization pass — Flash Attention on the CPU backend was slowing prefill (prompt-eval
    // barely faster than generation on the SD8). Disable it for the CPU/Q1_0 general path.
    cp.flash_attn_type = LLAMA_FLASH_ATTN_TYPE_DISABLED;
    llama_context * ctx = llama_init_from_model(g_model, cp);
    if (!ctx) { LOGe("ctx init failed"); return env->NewStringUTF("__ERROR__ ctx init failed"); }

    const llama_vocab * vocab = llama_model_get_vocab(g_model);

    std::vector<llama_token> toks =
        common_tokenize(ctx, prompt, /*add_special*/ false, /*parse_special*/ true);
    g_prompt_tokens = (int) toks.size();

    // S89 — refuse a prompt that cannot fit, rather than letting llama.cpp abort the process. Raising
    // n_batch above moved the ceiling; this makes hitting it survivable. A GGML_ABORT takes the whole
    // app down and with it every remaining anchor of a batch run (twice, this session); an
    // `__ERROR__` is caught per-anchor by the caller, which logs the failure and carries on.
    //
    // The room for generation is left deliberately: a prompt at exactly n_ctx would decode and then
    // have nowhere to put a single generated token.
    if ((int) toks.size() + (int) maxTokens > (int) cp.n_ctx) {
        LOGe("prompt too long: %d tok + %d gen > %d ctx", (int) toks.size(), (int) maxTokens, (int) cp.n_ctx);
        llama_free(ctx);
        return env->NewStringUTF("__ERROR__ prompt too long for context");
    }

    // --- sampler = host harness FIXED_SAMPLER + temp ---
    common_params_sampling sp;
    sp.temp  = temp;
    sp.top_p = topP;
    sp.top_k = topK;
    sp.min_p = minP;
    sp.seed  = (seed < 0) ? LLAMA_DEFAULT_SEED : (uint32_t) seed;
    common_sampler * smpl = common_sampler_init(g_model, sp);

    // --- decode the prompt (prefill), timed separately ---
    int64_t t0 = ggml_time_us();
    llama_batch pb = llama_batch_get_one(toks.data(), (int) toks.size());
    if (llama_decode(ctx, pb) != 0) LOGe("prompt decode failed");
    g_prompt_ms = (ggml_time_us() - t0) / 1000.0;

    // --- generation loop ---
    std::string out;
    int n_gen = 0;
    int64_t g0 = ggml_time_us();
    while (n_gen < maxTokens) {
        llama_token id = common_sampler_sample(smpl, ctx, -1);
        common_sampler_accept(smpl, id, /*is_generated*/ true);
        if (llama_vocab_is_eog(vocab, id)) break;
        out += common_token_to_piece(ctx, id, /*special*/ false);
        n_gen++;
        llama_batch nb = llama_batch_get_one(&id, 1);
        if (llama_decode(ctx, nb) != 0) { LOGe("gen decode failed"); break; }
    }
    g_gen_ms = (ggml_time_us() - g0) / 1000.0;
    g_gen_tokens = n_gen;

    LOGi("prompt %d tok / %.0f ms  |  gen %d tok / %.0f ms = %.2f tok/s",
         g_prompt_tokens, g_prompt_ms, g_gen_tokens, g_gen_ms,
         g_gen_ms > 0 ? g_gen_tokens * 1000.0 / g_gen_ms : 0.0);

    common_sampler_free(smpl);
    llama_free(ctx);
    return env->NewStringUTF(out.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeLastStats(JNIEnv * env, jobject) {
    char buf[256];
    snprintf(buf, sizeof(buf), "%d,%.1f,%d,%.1f",
             g_prompt_tokens, g_prompt_ms, g_gen_tokens, g_gen_ms);
    return env->NewStringUTF(buf);
}

extern "C" JNIEXPORT jstring JNICALL
Java_uk_co_zlurgg_bonsai_BonsaiLlama_nativeSystemInfo(JNIEnv * env, jobject) {
    return env->NewStringUTF(llama_print_system_info());
}
