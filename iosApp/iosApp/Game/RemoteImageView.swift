import Shared
import SwiftUI

/// S115 — **Pip's photos, fetched with an agent that says who we are, and failing out loud.**
///
/// This replaces `AsyncImage`, which the S114 port used and which **cannot carry a header**. That
/// left the postcard as the one request path in the app with no `User-Agent` on it: every Kotlin
/// fetcher sets `WEND_USER_AGENT`, Android's Coil pipeline sets `WEND_USER_AGENT_OKHTTP`, and this
/// sent URLSession's default — a string with no contact address, which Wikimedia's policy puts in
/// the lowest rate-limit class. S57/S62 found that as a 403 through Coil and S83 found it again as a
/// 429 on the anchor picker; both times the answer was the agent.
///
/// ## …and it says WHY it failed
///
/// **An image channel fails invisibly** (S108) — no text counter has anything to scan, so a dead
/// channel and a working one produce the same clean batch. S114's iOS bubble improved on that by
/// saying *"picture didn't load"* on screen, which is how this session's failure got noticed at all.
/// But a bare "didn't load" cannot be diagnosed after the fact: it is equally a 429, a 404, a
/// timeout, or an SVG that no decoder here can read — and that last one is a known live hazard, since
/// most Commons flags are SVG (`UnitImage.kt`). So the label carries the reason, and the next one
/// names itself instead of being reasoned about from a screenshot.
struct RemoteImageView<Content: View, Failure: View>: View {

    let url: URL?
    @ViewBuilder var content: (Image) -> Content
    @ViewBuilder var failure: (String) -> Failure

    private enum Phase: Equatable {
        case loading
        case loaded(UIImage)
        case failed(String)
    }

    @State private var phase: Phase = .loading

    var body: some View {
        Group {
            switch phase {
            case .loading:
                ProgressView().frame(maxWidth: .infinity, minHeight: 120)
            case .loaded(let image):
                content(Image(uiImage: image))
            case .failed(let reason):
                failure(reason)
            }
        }
        // Keyed on the URL so the blurred → sharp swap re-fetches rather than keeping the thumbnail.
        .task(id: url) { await load() }
    }

    private func load() async {
        guard let url else {
            phase = .failed("no address")
            return
        }
        phase = .loading
        do {
            let (data, response) = try await Self.session.data(from: url)
            if let http = response as? HTTPURLResponse, !(200..<300).contains(http.statusCode) {
                phase = .failed("HTTP \(http.statusCode)")
                return
            }
            guard let image = UIImage(data: data) else {
                // The live case this catches: Commons serves most flags as SVG, which UIImage cannot
                // decode any more than Coil can. Bytes arrived and there is still no picture.
                phase = .failed("not a readable image")
                return
            }
            phase = .loaded(image)
        } catch is CancellationError {
            // The view went away or the URL changed. Not a failure worth showing.
        } catch {
            phase = .failed((error as NSError).localizedDescription)
        }
    }

    /// One session for every image, carrying the agent and a disk cache.
    ///
    /// `URLSession.shared` is deliberately not used: its headers cannot be set, which is the whole
    /// reason `AsyncImage` could not be kept.
    private static var session: URLSession { ImageSession.shared }
}

private enum ImageSession {
    static let shared: URLSession = {
        let config = URLSessionConfiguration.default
        config.httpAdditionalHeaders = ["User-Agent": UserAgentKt.WEND_USER_AGENT_URLSESSION]
        config.urlCache = URLCache(memoryCapacity: 16 * 1024 * 1024,
                                   diskCapacity: 128 * 1024 * 1024)
        config.requestCachePolicy = .returnCacheDataElseLoad
        return URLSession(configuration: config)
    }()
}
