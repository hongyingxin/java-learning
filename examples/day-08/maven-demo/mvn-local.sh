#!/bin/sh
# 本机学习用：复用 IDEA 自带 Maven，不修改全局 PATH。
set -eu
cd "$(dirname "$0")"
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
maven_bin='/Applications/IntelliJ IDEA.app/Contents/plugins/maven-plugin/lib/maven3/bin/mvn'
if [ ! -f "$maven_bin" ]; then
  echo '未找到 IDEA 自带 Maven，请在 IDEA 的 Maven 面板运行，或调整此本机脚本路径。' >&2
  exit 1
fi
exec /bin/sh "$maven_bin" "$@"
