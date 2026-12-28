!macro customInstall
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.zip\shell\Khafif" "" "فك الضغط بخفيف"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.zip\shell\Khafif" "Icon" "$INSTDIR\${APP_EXECUTABLE_FILENAME}"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.zip\shell\Khafif\command" "" '"$INSTDIR\${APP_EXECUTABLE_FILENAME}" "%1"'
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.rar\shell\Khafif" "" "فك الضغط بخفيف"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.rar\shell\Khafif" "Icon" "$INSTDIR\${APP_EXECUTABLE_FILENAME}"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.rar\shell\Khafif\command" "" '"$INSTDIR\${APP_EXECUTABLE_FILENAME}" "%1"'
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.gz\shell\Khafif" "" "فك الضغط بخفيف"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.gz\shell\Khafif" "Icon" "$INSTDIR\${APP_EXECUTABLE_FILENAME}"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.gz\shell\Khafif\command" "" '"$INSTDIR\${APP_EXECUTABLE_FILENAME}" "%1"'
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.tar\shell\Khafif" "" "فك الضغط بخفيف"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.tar\shell\Khafif" "Icon" "$INSTDIR\${APP_EXECUTABLE_FILENAME}"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.tar\shell\Khafif\command" "" '"$INSTDIR\${APP_EXECUTABLE_FILENAME}" "%1"'
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.tgz\shell\Khafif" "" "فك الضغط بخفيف"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.tgz\shell\Khafif" "Icon" "$INSTDIR\${APP_EXECUTABLE_FILENAME}"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.tgz\shell\Khafif\command" "" '"$INSTDIR\${APP_EXECUTABLE_FILENAME}" "%1"'
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.zz\shell\Khafif" "" "فك الضغط بخفيف"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.zz\shell\Khafif" "Icon" "$INSTDIR\${APP_EXECUTABLE_FILENAME}"
  WriteRegStr HKCU "Software\Classes\SystemFileAssociations\.zz\shell\Khafif\command" "" '"$INSTDIR\${APP_EXECUTABLE_FILENAME}" "%1"'
!macroend

!macro customUnInstall
  DeleteRegKey HKCU "Software\Classes\SystemFileAssociations\.zip\shell\Khafif"
  DeleteRegKey HKCU "Software\Classes\SystemFileAssociations\.rar\shell\Khafif"
  DeleteRegKey HKCU "Software\Classes\SystemFileAssociations\.gz\shell\Khafif"
  DeleteRegKey HKCU "Software\Classes\SystemFileAssociations\.tar\shell\Khafif"
  DeleteRegKey HKCU "Software\Classes\SystemFileAssociations\.tgz\shell\Khafif"
  DeleteRegKey HKCU "Software\Classes\SystemFileAssociations\.zz\shell\Khafif"
!macroend
