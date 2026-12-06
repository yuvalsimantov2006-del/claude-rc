; WordBank למחשב — מתקין קטן (משתמש במנוע WebView2 שמובנה ב-Windows)
Unicode true
!ifndef VER
  !define VER "4.3.2"
!endif
!ifndef VER4
  !define VER4 "4.3.2.0"
!endif
!include "MUI2.nsh"
!include "LogicLib.nsh"

Name "WordBank"
Caption "התקנת WordBank ${VER}"
OutFile "WordBank-Setup.exe"
InstallDir "$LOCALAPPDATA\Programs\WordBank"
InstallDirRegKey HKCU "Software\WordBank" "InstallDir"
RequestExecutionLevel user
SetCompressor /SOLID /FINAL lzma
SetCompressorDictSize 32
BrandingText "WordBank ${VER}"

!define MUI_ICON "icon.ico"
!define MUI_UNICON "icon.ico"
!define MUI_ABORTWARNING
!define MUI_WELCOMEPAGE_TITLE "ברוך הבא ל־WordBank"
!define MUI_WELCOMEPAGE_TEXT "האפליקציה ללימוד אנגלית, עכשיו גם במחשב.$\r$\n$\r$\nההתקנה לא דורשת הרשאות מנהל, ותיצור קיצור דרך בשולחן העבודה ובתפריט התחל.$\r$\n$\r$\nלחץ על 'הבא' כדי להמשיך."
!define MUI_FINISHPAGE_RUN "$INSTDIR\WordBank.exe"
!define MUI_FINISHPAGE_RUN_TEXT "להפעיל את WordBank עכשיו"

!insertmacro MUI_PAGE_WELCOME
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
!define WV2 "{F3017226-FE2A-4295-8BDF-00C3A9A7E4C5}"

Function .onInit
  ; WebView2 מובנה ב-Windows 11 וברוב מחשבי Windows 10. אם חסר — מציעים להתקין
  ReadRegStr $0 HKLM "SOFTWARE\WOW6432Node\Microsoft\EdgeUpdate\Clients\${WV2}" "pv"
  ${If} $0 == ""
    ReadRegStr $0 HKLM "SOFTWARE\Microsoft\EdgeUpdate\Clients\${WV2}" "pv"
  ${EndIf}
  ${If} $0 == ""
    ReadRegStr $0 HKCU "Software\Microsoft\EdgeUpdate\Clients\${WV2}" "pv"
  ${EndIf}
  ${If} $0 == ""
  ${OrIf} $0 == "0.0.0.0"
    MessageBox MB_YESNO|MB_ICONINFORMATION "WordBank צריך את רכיב Microsoft Edge WebView2, ונראה שהוא לא מותקן במחשב.$\r$\n$\r$\nלפתוח את דף ההורדה הרשמי של Microsoft? (אחרי ההתקנה שלו, הפעל שוב את ההתקנה של WordBank)" IDNO +2
      ExecShell "open" "https://go.microsoft.com/fwlink/p/?LinkId=2124703"
  ${EndIf}
FunctionEnd

Section "WordBank" SecMain
  SectionIn RO
  nsExec::Exec 'taskkill /F /IM WordBank.exe'
  Sleep 1200
  Sleep 500
  ; שאריות מגרסה ישנה (Electron), אם הייתה
  RMDir /r "$INSTDIR\resources"
  RMDir /r "$INSTDIR\locales"
  Delete "$INSTDIR\*.dll"
  Delete "$INSTDIR\*.pak"
  Delete "$INSTDIR\*.bin"
  Delete "$INSTDIR\icudtl.dat"
  Delete "$INSTDIR\LICENSE*"
  Delete "$INSTDIR\vk_swiftshader_icd.json"
  SetOutPath "$INSTDIR"
  File "app\dist\WordBank\WordBank.exe"
  File "app\dist\WordBank\resources.neu"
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
  WriteRegDWORD HKCU "${UNKEY}" "EstimatedSize" 9500
SectionEnd

Section "Uninstall"
  nsExec::Exec 'taskkill /F /IM WordBank.exe'
  Sleep 500
  Delete "$DESKTOP\WordBank.lnk"
  Delete "$SMPROGRAMS\WordBank.lnk"
  Delete "$INSTDIR\WordBank.exe"
  Delete "$INSTDIR\resources.neu"
  Delete "$INSTDIR\Uninstall WordBank.exe"
  RMDir "$INSTDIR"
  DeleteRegKey HKCU "${UNKEY}"
  DeleteRegKey HKCU "Software\WordBank"
  ; ההתקדמות נשמרת בנפרד ולא נמחקת
SectionEnd
