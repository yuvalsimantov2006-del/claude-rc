# WordBank למחשב (Windows)

מתקין קטן (~3MB): משתמש ב-Neutralinojs ‏(v6.4.0) ובמנוע WebView2 שמובנה ב-Windows,
במקום לארוז דפדפן שלם. ההתקנה למשתמש הנוכחי, בלי הרשאות מנהל.

בנייה (Linux, בלי wine):

```sh
mkdir -p app/resources app/bin
cp neutralino.config.json app/
cp ../WordBank-<ver>.html app/resources/index.html
cp build/icon.png app/resources/icon.png
# bin/: neutralino-win_x64.exe מתוך neutralinojs-v6.4.0.zip (GitHub releases)
(cd app && npx @neutralinojs/neu@11.8.0 build)
# שינוי שם ל-WordBank.exe + אייקון ופרטי גרסה : node resedit.mjs app/dist/WordBank/WordBank.exe build/icon.ico <ver>.0
cp build/icon.ico . && makensis -DVER=<ver> -DVER4=<ver>.0.0 installer.nsi
```

התיקייה `electron/` היא הגרסה הקודמת (86MB, ארוזה עם Chromium), נשמרת לגיבוי.
