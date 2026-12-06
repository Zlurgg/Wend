# `fm-probe` — S110's proof that the Apple arm runs on the MAC, with no iPhone

Two throwaway Swift files, kept because they are the evidence that the whole arm is cheaper than the
plan assumed. **Neither is the harness**; the harness is S111's job
([`ios-foundation-models-arm`](../../docs/plans/ios-foundation-models-arm.md)).

```sh
swiftc -O avail.swift -o avail && ./avail
# AVAILABLE — the on-device model is usable on this machine

# replay.swift reads sys.txt + user.txt from the cwd; extract them from any game record:
#   python3 -c "import json;d=json.load(open(REC));oc=d['opener_cell']; \
#     open('sys.txt','w').write(oc['system_instruction']); \
#     open('user.txt','w').write(oc['user_message'])"
swiftc -O -parse-as-library replay.swift -o replay && ./replay
```

**Measured S110, macOS 26.6.2 / M3 / Xcode 26.6:** available; one real captured opener prompt
(1,198 + 6,186 chars, 1,768 Bonsai prompt-tokens) returned **817 chars in 6.4 s**, no refusal.
