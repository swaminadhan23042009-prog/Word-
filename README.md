# SWAMI DOC READER

Dark, offline-first Android PWA for reading `.docx` Word documents.

## Install
Deploy this repository with GitHub Pages or Vercel using HTTPS. Open it once in Chrome, then choose **Install app** / **Add to Home screen**. The service worker caches the app shell for offline use.

## Features
- Open `.docx` from phone storage; parsing happens locally.
- Search text, adjust font size, dark/light theme.
- Offline app shell; no document uploads.

## Limitations
- Legacy `.doc` is not supported.
- Complex Word layouts, charts, equations, headers/footers and embedded images may not render exactly like Word.
- Use a current Android Chrome browser.
