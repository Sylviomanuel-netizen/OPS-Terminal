#!/system/bin/sh
# OPS Terminal internal UI client. Local media preview and workspace control.
# The app accepts only specific directory names while the activity is visible.
umask 077
usage() {
    printf '%s\n' 'hypr [on|off|status|dwindle|stack|columns|master|float|style]' \
        'hypr play FILE.gif|FILE.mp4 · silent 15 s preview' \
        'With no argument, resume the saved layout. Off keeps your shells running.'
}
if [ "${1-}" = play ]; then
    [ "$#" -eq 2 ] || { echo 'Usage: hypr play FILE.gif|FILE.mp4' >&2; exit 2; }
    command -v python3 >/dev/null && command -v ffmpeg >/dev/null || {
        echo 'Install playback tools with pkg install python ffmpeg' >&2; exit 1; }
    exec python3 -I - "$2" <<'PY'
import base64, os, signal, subprocess, sys, time
from pathlib import Path
path=Path(sys.argv[1]).resolve()
if not sys.stdout.isatty() or os.environ.get('TMUX'):
    sys.exit('Use a direct OPS Terminal pane outside tmux.')
if not path.is_file() or not 12 <= path.stat().st_size <= 64*1024**2:
    sys.exit('Choose a local GIF or MP4 up to 64 MiB.')
with path.open('rb') as src:
    hdr=src.read(12)
fmt='gif' if hdr[:6] in (b'GIF87a',b'GIF89a') else 'mov' if hdr[4:8]==b'ftyp' else None
if not fmt: sys.exit('Expected GIF or MP4.')
fps=8
cmd=['ffmpeg','-nostdin','-v','error','-protocol_whitelist','file','-f',fmt,
     '-threads','2','-i',str(path),'-map','0:v:0','-an','-sn','-dn','-t','15',
     '-vf','fps=8,scale=min(1920\\,iw):min(1920\\,ih):force_original_aspect_ratio=decrease:force_divisible_by=2',
     '-frames:v','120','-threads','2','-c:v','mjpeg','-q:v','6','-f','image2pipe','pipe:1']
def interrupted(*_): raise KeyboardInterrupt
signal.signal(signal.SIGTERM,interrupted)
out=sys.stdout.buffer
def send(data):
    out.write(data)
    out.flush()
n=0
proc=subprocess.Popen(cmd,stdout=subprocess.PIPE,stdin=subprocess.DEVNULL)
try:
    buf=bytearray()
    while True:
        chunk=proc.stdout.read1(65536)
        if not chunk: break
        buf.extend(chunk)
        if len(buf)>4*1024**2: sys.exit('Frame too large.')
        while (end:=buf.find(b'\xff\xd9'))>=0:
            jpg=bytes(buf[:end+2])
            del buf[:end+2]
            if not n:
                send(b'\033[?1049h\033[?25l\033[2J')
                start=time.monotonic()
            delay=start+n/fps-time.monotonic()
            n+=1
            if delay < -1/fps: continue
            time.sleep(max(0,delay))
            send(b'\033[H\033]1337;File=inline=1;width=100%;height=90%;preserveAspectRatio=1:'+base64.b64encode(jpg)+b'\007')
    if proc.wait() or not n: sys.exit('Unable to play this clip.')
    time.sleep(1/fps)
except KeyboardInterrupt:
    sys.exit(130)
finally:
    if proc.poll() is None:
        proc.terminate()
        try: proc.wait(timeout=2)
        except subprocess.TimeoutExpired: proc.kill(); proc.wait()
    if n: send(b'\033[?25h\033[?1049l')
PY
fi
if [ "$#" -gt 1 ]; then usage >&2; exit 2; fi
op=${1-on}
case "$op" in
    on|off|status|dwindle|stack|columns|master|float|style) ;;
    -h|--help|help) usage; exit 0 ;;
    *) usage >&2; exit 2 ;;
esac
case "$0" in
    */*) inbox=${0%/*}/../inbox ;;
    *) printf '%s\n' 'Run the installed hypr command.' >&2; exit 1 ;;
esac
if [ ! -d "$inbox" ]; then
    printf '%s\n' 'Open OPS Terminal first.' >&2
    exit 1
fi
request=$(mktemp -d "$inbox/q-$op-XXXXXXXXXX") || exit 1
key=${request##*/}
cleanup() {
    rmdir "$request" 2>/dev/null || :
    for reply in "$inbox/r-$key-"*; do
        if [ -d "$reply" ]; then rmdir "$reply" 2>/dev/null || :; fi
    done
}
trap cleanup EXIT
trap 'exit 130' HUP INT TERM
n=0
while [ "$n" -lt 60 ]; do
    for reply in "$inbox/r-$key-"*; do
        [ -d "$reply" ] || continue
        case "${reply##*-}" in
            classic|dwindle|stack|columns|master|float|style)
                printf 'OPS · %s\n' "${reply##*-}"
                exit 0 ;;
            busy) printf '%s\n' 'Close the open menu and try again.' >&2; exit 1 ;;
        esac
    done
    sleep 0.05 || exit 1
    n=$((n + 1))
done
printf '%s\n' 'No reply. Keep OPS Terminal visible and check with hypr status.' >&2
exit 1
