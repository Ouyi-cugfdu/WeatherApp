package com.liuxiaoyu.WeatherApp
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val _weatherData = MutableLiveData<WeatherResponse>()
    val weatherData: LiveData<WeatherResponse> = _weatherData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun fetchWeather(cityCode: String, apiKey: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val response = RetrofitClient.weatherService.getWeather(cityCode, "all", apiKey)
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.status == "1") {
                            _weatherData.value = it
                        } else {
                            _errorMessage.value = "API返回错误: ${it.info}"
                        }
                    } ?: run {
                        _errorMessage.value = "返回数据为空"
                    }
                } else {
                    _errorMessage.value = "请求失败: ${response.code()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "网络错误: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}