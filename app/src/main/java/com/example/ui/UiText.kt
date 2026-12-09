package com.example.ui

import com.example.model.AnalysisFocus
import com.example.model.AppLanguage
import com.example.model.InspectorTab
import com.example.model.PermissionRisk

object UiCopy {
    fun appTitle(lang: AppLanguage) = "File Inspector"

    fun appTagline(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "AI ફાઇલ, વિડિયો અને APK તપાસકર્તા"
        AppLanguage.ENGLISH -> "AI File, Media & APK Inspector"
    }

    fun emptyHeadline(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "કોઈપણ ફાઇલ, વિડિયો કે APK તપાસો"
        AppLanguage.ENGLISH -> "Inspect any File, Video, or APK"
    }

    fun emptyBody(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "SHA-256 હેશ, APK પરમિશન, નેટિવ લાઇબ્રેરી, મીડિયા મેટાડેટા અને Gemini AI સુરક્ષા વિશ્લેષણ તરત જ મેળવો."
        AppLanguage.ENGLISH -> "Extract SHA-256 hashes, APK permissions, DEX & native libraries, media streams, and live Gemini AI security analysis."
    }

    fun pickFilePrimary(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "ફાઇલ / વિડિયો / APK પસંદ કરો"
        AppLanguage.ENGLISH -> "Select File / Video / APK"
    }

    fun inspectingNow(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "ફાઇલની તપાસ ચાલુ છે..."
        AppLanguage.ENGLISH -> "Inspecting file metadata..."
    }

    fun pickAnother(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "નવી ફાઇલ"
        AppLanguage.ENGLISH -> "Inspect File"
    }

    fun aiActiveBadge(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "Gemini AI સક્રિય • API Key વગર"
        AppLanguage.ENGLISH -> "Gemini AI Active • Secured"
    }

    fun tabLabel(tab: InspectorTab, lang: AppLanguage) = when (tab) {
        InspectorTab.OVERVIEW -> if (lang == AppLanguage.GUJARATI) "વિગતો" else "Overview"
        InspectorTab.AI_ANALYSIS -> if (lang == AppLanguage.GUJARATI) "AI વિશ્લેષણ" else "AI Analysis"
        InspectorTab.RAW_LOG -> if (lang == AppLanguage.GUJARATI) "Raw મેટાડેટા" else "Raw Log"
    }

    fun focusLabel(focus: AnalysisFocus, lang: AppLanguage) = when (focus) {
        AnalysisFocus.OVERVIEW -> if (lang == AppLanguage.GUJARATI) "સારાંશ" else "Overview"
        AnalysisFocus.SECURITY -> if (lang == AppLanguage.GUJARATI) "સુરક્ષા ઓડિટ" else "Security"
        AnalysisFocus.TECHNICAL -> if (lang == AppLanguage.GUJARATI) "ટેકનિકલ" else "Technical"
    }

    fun riskLabel(risk: PermissionRisk, lang: AppLanguage) = when (risk) {
        PermissionRisk.HIGH -> if (lang == AppLanguage.GUJARATI) "ઉચ્ચ જોખમ" else "High"
        PermissionRisk.SENSITIVE -> if (lang == AppLanguage.GUJARATI) "સંવેદનશીલ" else "Sensitive"
        PermissionRisk.NORMAL -> if (lang == AppLanguage.GUJARATI) "સામાન્ય" else "Normal"
    }

    fun recentSessionTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "તાજેતરની તપાસ"
        AppLanguage.ENGLISH -> "Recent This Session"
    }

    fun aiAnalyzing(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "Gemini AI મેટાડેટાનું વિશ્લેષણ કરી રહ્યું છે..."
        AppLanguage.ENGLISH -> "Gemini AI is analyzing metadata..."
    }

    fun retryLabel(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "ફરી પ્રયાસ કરો"
        AppLanguage.ENGLISH -> "Retry"
    }

    fun copiedMessage(lang: AppLanguage, label: String) = when (lang) {
        AppLanguage.GUJARATI -> "$label ક્લિપબોર્ડ પર કોપી થયું"
        AppLanguage.ENGLISH -> "$label copied to clipboard"
    }

    fun shareReportTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "તપાસ રિપોર્ટ શેર કરો"
        AppLanguage.ENGLISH -> "Share Inspection Report"
    }

    fun viewFullAi(lang: AppLanguage) = when (lang) {
        AppLanguage.GUJARATI -> "સંપૂર્ણ AI રિપોર્ટ જુઓ"
        AppLanguage.ENGLISH -> "Open Full AI Report"
    }
}
