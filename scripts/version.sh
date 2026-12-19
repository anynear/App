#!/usr/bin/env bash
# Version of a build (Semantic Versioning 2.0.0), printed as key=value lines for $GITHUB_OUTPUT:
#
#   Tag vX.Y.Z              version X.Y.Z, build number VERSION_CODE_BASE + 2n + 1
#   Tag vX.Y.Z-pre.<build>  pre-release X.Y.Z-pre.<build>, build number VERSION_CODE_BASE + 2n; X.Y.Z is the open version:
#                           the highest release-notes/X.Y.Z.md that has no tag vX.Y.Z yet. The tag must carry exactly
#                           this version and build number, otherwise the run stops and names the tag that fits.
#   main                    the same values as the pre-release tag of this commit would give (build.yml builds the app
#                           from main under this name; release.yml starts from tags only)
#
# n = number of commits up to HEAD. A pre-release sorts before its version (0.9.0-pre.10030 < 0.9.0-pre.10032 < 0.9.0),
# and the tag vX.Y.Z on the same commit gets the next build number, so that it installs as an update.
#
#   GITHUB_REF=refs/heads/main VERSION_CODE_BASE=10000 scripts/version.sh
set -euo pipefail

here="$(cd "$(dirname "$0")/.." && pwd)"
ref="${GITHUB_REF:?GITHUB_REF is not set}"
base="${VERSION_CODE_BASE:-0}"
die() { echo "::error::$*" >&2; exit 1; }

cd "$here"
git merge-base --is-ancestor HEAD origin/main || die "$ref is not on main."
count=$(git rev-list --count HEAD)
commit=$(git rev-parse --short=7 HEAD)

# The open version and the pre-release of this commit.
open_version() {
  marketing=$(find release-notes -maxdepth 1 -name '*.md' -exec basename {} .md \; | grep -E '^[0-9]+\.[0-9]+\.[0-9]+$' | sort -V | tail -1 || true)
  [ -n "$marketing" ] || die "There is no release-notes/X.Y.Z.md for the next version."
  [ -z "$(git tag --list "v$marketing")" ] || die "v$marketing is already released. Add release-notes/<next version>.md first."
  code=$((base + 2 * count))
  name="$marketing-pre.$code"
  pre=true
}

if [[ "$ref" == refs/tags/* ]]; then
  tag="${ref#refs/tags/}"
  if [[ "$tag" =~ ^v([0-9]+\.[0-9]+\.[0-9]+)$ ]]; then
    marketing="${BASH_REMATCH[1]}"
    name="$marketing"
    code=$((base + 2 * count + 1))
    pre=false
  elif [[ "$tag" =~ ^v[0-9]+\.[0-9]+\.[0-9]+-pre\.[0-9]+$ ]]; then
    open_version
    [ "$tag" = "v$name" ] || die "The pre-release of commit $commit is v$name, not $tag."
  else
    die "Releases only from a tag vX.Y.Z or vX.Y.Z-pre.<build>, not from $tag."
  fi
elif [ "$ref" = refs/heads/main ]; then
  open_version
else
  die "Builds only from main or a tag vX.Y.Z or vX.Y.Z-pre.<build>, not from $ref."
fi

echo "name=$name"
echo "tag=v$name"
echo "marketing=$marketing"
echo "code=$code"
echo "pre=$pre"
echo "commit=$commit"
echo "date=$(git log -1 --format=%cI)"
