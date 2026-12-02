#!/usr/bin/env bash
# Preserve release records in a separate, fast-forward-only branch.
set -euo pipefail

staging=$(realpath "$1")
version=${RELEASE_TAG#v}
source_name="QuickLaunch-$version-source.zip"
archive_ref=refs/heads/release-archive
work=$(mktemp -d)
trap 'git worktree remove --force "$work/archive" >/dev/null 2>&1 || true; rm -rf "$work"' EXIT

mkdir "$work/record"
for file in "$source_name" "$source_name.sha256" QuickLaunch.apk.sha256 \
    QuickLaunch.apk.certificate.sha256 verification.json LICENSE NOTICE.md THIRD_PARTY_NOTICES.md; do
  cp "$staging/$file" "$work/record/$file"
done
printf '%s\n' "$GITHUB_SHA" > "$work/record/source-commit.txt"
cat > "$work/record/README.md" <<DOC
# QuickLaunch $RELEASE_TAG release records

- [Complete corresponding source (ZIP)]($source_name), including build files and pinned dependency sources
- [Source archive SHA-256]($source_name.sha256)
- [APK SHA-256](QuickLaunch.apk.sha256)
- [Signing certificate SHA-256](QuickLaunch.apk.certificate.sha256)
- [APK verification report](verification.json)
- [Source commit](https://github.com/$GH_REPO/tree/$GITHUB_SHA)
- [GPL-3.0 license](LICENSE), [attribution](NOTICE.md), and [third-party notices](THIRD_PARTY_NOTICES.md)
DOC

git fetch --no-tags origin "$archive_ref"
git worktree add --detach "$work/archive" FETCH_HEAD
if [[ -e "$work/archive/$RELEASE_TAG" ]]; then
  # A retry may reuse a record for the same source and APK. Keep its original archive bytes.
  for file in README.md source-commit.txt QuickLaunch.apk.sha256 QuickLaunch.apk.certificate.sha256 \
      verification.json LICENSE NOTICE.md THIRD_PARTY_NOTICES.md; do
    cmp "$work/record/$file" "$work/archive/$RELEASE_TAG/$file"
  done
  (cd "$work/archive/$RELEASE_TAG" && sha256sum -c "$source_name.sha256")
else
  cp -R "$work/record" "$work/archive/$RELEASE_TAG"
  git -C "$work/archive" add -- "$RELEASE_TAG"
  git -C "$work/archive" -c user.name='github-actions[bot]' \
    -c user.email='41898282+github-actions[bot]@users.noreply.github.com' \
    commit -m "Archive QuickLaunch $RELEASE_TAG release records [skip ci]"
  gh auth setup-git --hostname github.com
  git -C "$work/archive" push origin "HEAD:$archive_ref"
fi

archive_commit=$(git -C "$work/archive" rev-parse HEAD)
raw="https://raw.githubusercontent.com/$GH_REPO/$archive_commit/$RELEASE_TAG"
for file in "$work/archive/$RELEASE_TAG/"*; do
  curl -q --fail --location --silent --show-error --proto '=https' \
    --retry 4 --retry-all-errors "$raw/${file##*/}" -o "$work/download"
  cmp "$file" "$work/download"
done
{
  printf 'source_url=%s/%s\n' "$raw" "$source_name"
  printf 'records_url=https://github.com/%s/tree/%s/%s\n' "$GH_REPO" "$archive_commit" "$RELEASE_TAG"
} >> "$GITHUB_OUTPUT"
