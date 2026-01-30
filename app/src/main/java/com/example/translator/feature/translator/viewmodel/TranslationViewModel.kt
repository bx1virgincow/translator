package com.example.translator.feature.translator.viewmodel

import TranslationEntity
import com.example.translator.feature.translator.data.repository.TranslationRepository
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationViewModel(private val repository: TranslationRepository) : ViewModel(){
    private val _translation = MutableStateFlow<String>("")
    val translation: StateFlow<String> = _translation

    val history: StateFlow<List<TranslationEntity>> = repository.history.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        emptyList()
    )

    fun translateText(text: String, source: String, target: String){
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(source)
            .setTargetLanguage(target)
            .build()

        val translator = Translation.getClient(options)

        translator.downloadModelIfNeeded()
            .addOnSuccessListener {
                translator.translate(text)
                    .addOnSuccessListener { translatedText->
                        _translation.value = translatedText

                        viewModelScope.launch {
                            repository.saveTranslation(
                                TranslationEntity(
                                    original = text,
                                    translated = translatedText,
                                    sourceLang = source,
                                    targetLang = target
                                )
                            )
                        }
                    }
                    .addOnFailureListener {
                        _translation.value = "Error translating"
                    }
            }
            .addOnFailureListener {
                _translation.value = "Model download failed"
            }
    }
}