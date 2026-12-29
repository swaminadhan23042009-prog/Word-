# SWAMI DOC READER

Dark, offline-first Android PWA for reading `.docx` Word documents and PDF files.

## Install
Deploy this repository with GitHub Pages or Vercel using HTTPS. Open it once in Chrome, then choose **Install app** / **Add to Home screen**. The service worker caches the app shell for offline use.

## Features
- Open `.docx` Word files from phone storage; parsing happens locally.
- Open local PDF files using the browser's built-in PDF viewer (no PDF library download or network needed).
- Search Word text, adjust Word font size, dark/light theme.
- PDF zoom and navigation depend on the Android browser's built-in PDF viewer.
- Offline app shell; no document uploads.

## Limitations
- Legacy `.doc` is not supported.
- PDF display depends on the browser's native PDF support. If the browser downloads rather than previews PDFs, open the downloaded file with a PDF viewer app.
- Complex Word layouts, charts, equations, headers/footers and embedded images may not render exactly like Word.
- Use a current Android Chrome browser.
