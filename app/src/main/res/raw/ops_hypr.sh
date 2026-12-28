#!/system/bin/sh
# OPS Terminal internal UI client. No terminal escape commands, sockets or broadcasts.
# The app accepts only specific directory names while the activity is visible.
umask 077
usage() {
    printf '%s\n' 'hypr [on|off|status|dwindle|stack|columns|master|float|style]' \
        'With no argument, resume the saved layout. Off keeps your shells running.'
}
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
