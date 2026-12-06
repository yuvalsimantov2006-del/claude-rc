# WordBank למחשב (Windows)

עטיפת Electron סביב אותו קובץ HTML של האפליקציה.

בנייה (Linux, בלי wine):

```sh
cp ../WordBank-<ver>.html index.html      # הקובץ שנטען בחלון
npm i -D electron@33.2.1 electron-builder@25.1.8 resedit@2.0.3
npx electron-builder --win dir --x64       # dist/win-unpacked (האייקון נקבע ב-afterPack.js)
makensis -DVER=<ver> -DVER4=<ver>.0.0 installer.nsi   # dist/WordBank-Setup-<ver>.exe
```

המתקין מתקין למשתמש הנוכחי (‎%LOCALAPPDATA%\Programs\WordBank‎), בלי הרשאות מנהל,
יוצר קיצורי דרך בשולחן העבודה ובתפריט התחל, ונרשם ב"אפליקציות מותקנות" להסרה.
הנתונים נשמרים ב-‎%APPDATA%\WordBank‎ ונשארים גם אחרי הסרה או עדכון.
