; WordBank למחשב — מתקין Windows (לכל משתמש, בלי הרשאות מנהל)
Unicode true
!ifndef VER
  !define VER "4.1"
!endif
!ifndef VER4
  !define VER4 "4.1.0.0"
!endif
!include "MUI2.nsh"

Name "WordBank"
Caption "התקנת WordBank ${VER}"
OutFile "dist\WordBank-Setup-${VER}.exe"
InstallDir "$LOCALAPPDATA\Programs\WordBank"
InstallDirRegKey HKCU "Software\WordBank" "InstallDir"
RequestExecutionLevel user
SetCompressor /SOLID lzma
BrandingText "WordBank ${VER}"

!define MUI_ICON "build\icon.ico"
!define MUI_UNICON "build\icon.ico"
!define MUI_ABORTWARNING
!define MUI_WELCOMEPAGE_TITLE "ברוך הבא ל־WordBank"
!define MUI_WELCOMEPAGE_TEXT "האפליקציה ללימוד אנגלית, עכשיו גם במחשב.$\r$\n$\r$\nההתקנה לא דורשת הרשאות מנהל, ותיצור קיצור דרך בשולחן העבודה ובתפריט התחל.$\r$\n$\r$\nלחץ על 'הבא' כדי להמשיך."
!define MUI_FINISHPAGE_RUN "$INSTDIR\WordBank.exe"
!define MUI_FINISHPAGE_RUN_TEXT "להפעיל את WordBank עכשיו"

!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "Hebrew"

VIProductVersion "${VER4}"
VIAddVersionKey /LANG=${LANG_HEBREW} "ProductName" "WordBank"
VIAddVersionKey /LANG=${LANG_HEBREW} "FileDescription" "WordBank Setup"
VIAddVersionKey /LANG=${LANG_HEBREW} "FileVersion" "${VER}"
VIAddVersionKey /LANG=${LANG_HEBREW} "ProductVersion" "${VER}"
VIAddVersionKey /LANG=${LANG_HEBREW} "CompanyName" "WordBank"
VIAddVersionKey /LANG=${LANG_HEBREW} "LegalCopyright" "WordBank"

!define UNKEY "Software\Microsoft\Windows\CurrentVersion\Uninstall\WordBank"

Section "WordBank" SecMain
  SectionIn RO
  ; עדכון: סוגרים גרסה פתוחה ומנקים קבצים ישנים (הנתונים שלך נשמרים בנפרד ולא נמחקים)
  nsExec::Exec 'taskkill /F /IM WordBank.exe'
  Sleep 600
  RMDir /r "$INSTDIR\resources"
  RMDir /r "$INSTDIR\locales"
  SetOutPath "$INSTDIR"
  File /r "dist\win-unpacked\*.*"
  WriteUninstaller "$INSTDIR\Uninstall WordBank.exe"

  CreateShortcut "$DESKTOP\WordBank.lnk" "$INSTDIR\WordBank.exe" "" "$INSTDIR\WordBank.exe" 0
  CreateShortcut "$SMPROGRAMS\WordBank.lnk" "$INSTDIR\WordBank.exe" "" "$INSTDIR\WordBank.exe" 0

  WriteRegStr HKCU "Software\WordBank" "InstallDir" "$INSTDIR"
  WriteRegStr HKCU "${UNKEY}" "DisplayName" "WordBank"
  WriteRegStr HKCU "${UNKEY}" "DisplayVersion" "${VER}"
  WriteRegStr HKCU "${UNKEY}" "Publisher" "WordBank"
  WriteRegStr HKCU "${UNKEY}" "DisplayIcon" "$INSTDIR\WordBank.exe"
  WriteRegStr HKCU "${UNKEY}" "InstallLocation" "$INSTDIR"
  WriteRegStr HKCU "${UNKEY}" "UninstallString" '"$INSTDIR\Uninstall WordBank.exe"'
  WriteRegDWORD HKCU "${UNKEY}" "NoModify" 1
  WriteRegDWORD HKCU "${UNKEY}" "NoRepair" 1
SectionEnd

Section "Uninstall"
  nsExec::Exec 'taskkill /F /IM WordBank.exe'
  Sleep 600
  Delete "$DESKTOP\WordBank.lnk"
  Delete "$SMPROGRAMS\WordBank.lnk"
  RMDir /r "$INSTDIR"
  DeleteRegKey HKCU "${UNKEY}"
  DeleteRegKey HKCU "Software\WordBank"
  ; ההתקדמות (‎%APPDATA%\WordBank‎) נשארת, כדי שהתקנה מחדש תמשיך מאותה נקודה
SectionEnd
