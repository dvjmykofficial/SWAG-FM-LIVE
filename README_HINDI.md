# SWAG FM LIVE — Simple Radio App

यह ऐप जानबूझकर सरल रखा गया है। इसमें केवल तीन playback स्रोत हैं:

1. **Phone music:** फोन से एक audio file चुनकर चलाएँ।
2. **Online audio/radio:** किसी सार्वजनिक direct MP3/AAC या internet-radio stream URL को paste करके चलाएँ।
3. **YouTube:** YouTube video या live URL paste करके ऐप के अंदर YouTube player में चलाएँ।

नीचे Pause और Stop बटन हैं। कोई DJ mixer, emulator, PRISM या अलग broadcasting app इस player के लिए आवश्यक नहीं है।

## सीमाएँ
- यह एक **radio player** है: यह आपके फोन से गाना बजाता है और online sources चलाता है। यह अपने-आप इंटरनेट पर आपका live radio broadcast नहीं करता।
- YouTube link ऐप के अंदर embedded YouTube player में खुलेगा। YouTube की अपनी playback, ads, region और copyright restrictions लागू रहेंगी।
- Spotify/YouTube Music जैसे DRM या login-protected platforms के गाने third-party player में सीधे चलाने की अनुमति/तकनीकी access नहीं देते। ऐसे platform links को direct MP3 stream URL की तरह नहीं चलाया जा सकता।
- Online audio के लिए direct public audio stream URL चाहिए; सामान्य webpage URL या YouTube URL direct audio stream नहीं होता।
- केवल वही संगीत चलाएँ/प्रसारित करें जिसके उपयोग के अधिकार आपके पास हों।

## फोन से APK बनाना
1. ZIP को GitHub repository में upload करें।
2. GitHub के Actions tab में Android APK workflow run करें।
3. Workflow artifact से debug APK डाउनलोड करें और Android पर install करें।
4. यह source project है, पहले build करके test करना आवश्यक है।

## Build workflow
GitHub Actions workflow file: `.github/workflows/build-apk.yml`
