package edu.silviokta.utsandroid_if13_10122990_silvi.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.silviokta.utsandroid_if13_10122990_silvi.model.RegistrationModel
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor() : ViewModel() {

    private val _form = MutableLiveData(RegistrationModel())
    val form: LiveData<RegistrationModel> = _form

    /** Ubah form dengan transformasi immutabel */
    fun updateForm(transform: (RegistrationModel) -> RegistrationModel) {
        val current = _form.value ?: RegistrationModel()
        _form.value = transform(current)
    }

    fun isValid(): Boolean {
        val f = _form.value ?: return false
        return f.jenisTes.isNotBlank() &&
                f.tglTerkonfirmasi.isNotBlank() &&
                f.nik.length in 8..20 &&
                f.nama.isNotBlank() &&
                f.tglLahir.isNotBlank() &&
                f.jenisKelamin.isNotBlank() &&
                f.hubungan.isNotBlank() &&
                f.agree
    }
}