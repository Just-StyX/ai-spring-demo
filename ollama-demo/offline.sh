mkdir -p src/main/resources/static/vendor/katex/fonts
BASE="https://cdn.jsdelivr.net/npm"

# 1. Tailwind CSS v4 browser runtime
curl -fL "$BASE/@tailwindcss/browser@4" \
  -o src/main/resources/static/vendor/tailwindcss-browser.js

# 2. Marked.js (Markdown parser)
curl -fL "$BASE/marked/marked.min.js" \
  -o src/main/resources/static/vendor/marked.min.js

# 3. Highlight.js (GitHub Dark theme + browser bundle)
curl -fL "$BASE/highlight.js@11.11.1/styles/github-dark.min.css" \
  -o src/main/resources/static/vendor/github-dark.min.css
curl -fL "$BASE/@highlightjs/cdn-assets@11.11.1/highlight.min.js" \
  -o src/main/resources/static/vendor/highlight.min.js

# 4. KaTeX (CSS, core JS, auto-render JS, and WOFF2 fonts)
curl -fL "$BASE/katex@0.16.21/dist/katex.min.css" \
  -o src/main/resources/static/vendor/katex/katex.min.css
curl -fL "$BASE/katex@0.16.21/dist/katex.min.js" \
  -o src/main/resources/static/vendor/katex/katex.min.js
curl -fL "$BASE/katex@0.16.21/dist/contrib/auto-render.min.js" \
  -o src/main/resources/static/vendor/katex/auto-render.min.js

# 5. Download all KaTeX WOFF2 fonts referenced by katex.min.css
grep -oE 'fonts/KaTeX_[^")]+?\.woff2' src/main/resources/static/vendor/katex/katex.min.css | sort -u | while read -r font; do
  curl -fL "$BASE/katex@0.16.21/dist/$font" \
    -o "src/main/resources/static/vendor/katex/$font"
done
