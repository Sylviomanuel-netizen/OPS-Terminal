#!/data/data/com.termux/files/usr/bin/bash
# OPS-Terminal inline image helper. Sends bytes to the current terminal only.
set -euo pipefail
die() { printf 'ops-img: %s\n' "$1" >&2; exit 2; }
[[ $# == 1 || $# == 2 ]] || die 'usage: bash ops-img FILE [width, e.g. 80% or 640px]'
[[ ${TERMUX_VERSION-} =~ ^2[.]0[.]0-hd[.][12]([+][0-9a-f]{7,40})?$ ]] || die 'open a new shell in the OPS-Terminal HD preview first'
[[ -z ${TMUX-} && -z ${STY-} ]] || die 'use a direct OPS-Terminal shell outside tmux or screen'
[[ -t 1 ]] || die 'stdout must be a terminal'
width=${2-100%}
[[ $width =~ ^(auto|[1-9][0-9]{0,3}(px)?|([1-9][0-9]?|100)%)$ ]] || die 'invalid width'
[[ -f $1 && -r $1 ]] || die 'choose a readable local image file'
exec 3< "$1"
size=$(wc -c <&3)
(( size > 0 && size <= 9437184 )) || die 'file must be 1 byte to 9 MiB'
exec 3<&-
magic=$(od -An -N12 -tx1 < "$1" | tr -d ' \n')
case $magic in
    89504e470d0a1a0a*|ffd8ff*|52494646????????57454250) ;;
    *) die 'choose PNG, JPEG or still WebP' ;;
esac
trap 'printf "\030" >&1' EXIT
printf '\033]1337;File=inline=1;size=%s;width=%s;preserveAspectRatio=1:' "$size" "$width"
head -c "$size" < "$1" | base64 | tr -d '\r\n'
printf '\007\r\n'
trap - EXIT
