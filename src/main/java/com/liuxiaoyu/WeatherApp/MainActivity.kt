package com.liuxiaoyu.WeatherApp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: WeatherViewModel
    private lateinit var etCityCode: EditText
    private lateinit var btnSearch: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var cardCurrentWeather: CardView
    private lateinit var tvCity: TextView
    private lateinit var tvReportTime: TextView
    private lateinit var tvWeatherCondition: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvHighTemp: TextView
    private lateinit var tvLowTemp: TextView
    private lateinit var llForecastContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 使用代码创建布局，避免使用R.layout
        createLayoutProgrammatically()

        initViews()
        initViewModel()
        setupListeners()

        // 默认加载北京天气
        loadDefaultWeather()
    }

    private fun createLayoutProgrammatically() {
        // 创建主布局
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFF5F7FA.toInt())
        }

        // 顶部搜索栏
        val searchLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20.dpToPx()
            }
        }

        etCityCode = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 48.dpToPx()).apply {
                weight = 1f
            }
            hint = "输入城市代码，如：110101"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setPadding(16.dpToPx(), 0, 0, 0)
            setText("110101")
            textSize = 16f
        }

        btnSearch = Button(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                48.dpToPx()
            ).apply {
                marginStart = 12.dpToPx()
            }
            text = "查询"
            setBackgroundColor(0xFF2196F3.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(24.dpToPx(), 0, 24.dpToPx(), 0)
            textSize = 16f
        }

        searchLayout.addView(etCityCode)
        searchLayout.addView(btnSearch)
        mainLayout.addView(searchLayout)

        // 加载进度条
        progressBar = ProgressBar(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = android.view.Gravity.CENTER
            }
            visibility = View.GONE
        }
        mainLayout.addView(progressBar)

        // 当前天气卡片
        cardCurrentWeather = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20.dpToPx()
            }
            radius = 16.dpToPx().toFloat()
            cardElevation = 4.dpToPx().toFloat()
            visibility = View.GONE
        }

        val cardContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dpToPx(), 24.dpToPx(), 24.dpToPx(), 24.dpToPx())
            setBackgroundColor(0xFF2196F3.toInt())
        }

        // 城市和时间布局
        val cityTimeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16.dpToPx()
            }
        }

        tvCity = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
            }
            text = "北京"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        tvReportTime = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = "更新时间"
            textSize = 12f
            setTextColor(0xFFE0E0E0.toInt())
        }

        cityTimeLayout.addView(tvCity)
        cityTimeLayout.addView(tvReportTime)
        cardContent.addView(cityTimeLayout)

        // 天气状况
        tvWeatherCondition = TextView(this).apply {
            text = "晴"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8.dpToPx()
            }
        }
        cardContent.addView(tvWeatherCondition)

        // 温度
        tvTemperature = TextView(this).apply {
            text = "25°"
            textSize = 48f
            setTextColor(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16.dpToPx()
            }
        }
        cardContent.addView(tvTemperature)

        // 最高最低温度布局
        val tempLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        tvHighTemp = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
            }
            text = "最高：25°"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
        }

        tvLowTemp = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
            }
            text = "最低：18°"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
        }

        tempLayout.addView(tvHighTemp)
        tempLayout.addView(tvLowTemp)
        cardContent.addView(tempLayout)

        cardCurrentWeather.addView(cardContent)
        mainLayout.addView(cardCurrentWeather)

        // 天气预报标题
        val forecastTitle = TextView(this).apply {
            text = "未来几天天气预报"
            textSize = 18f
            setTextColor(0xFF333333.toInt())
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12.dpToPx()
            }
        }
        mainLayout.addView(forecastTitle)

        // 天气预报列表
        val scrollView = android.widget.ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply {
                weight = 1f
            }
        }

        llForecastContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        scrollView.addView(llForecastContainer)
        mainLayout.addView(scrollView)

        setContentView(mainLayout)
    }

    private fun initViews() {
        // 视图已经在 createLayoutProgrammatically 中初始化了
    }

    private fun initViewModel() {
        viewModel = ViewModelProvider(this)[WeatherViewModel::class.java]

        // 观察加载状态
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnSearch.isEnabled = !isLoading
        }

        // 观察天气数据
        viewModel.weatherData.observe(this) { weatherData ->
            if (weatherData.forecasts.isNotEmpty()) {
                updateWeatherUI(weatherData)
            }
        }

        // 观察错误信息
        viewModel.errorMessage.observe(this) { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                showErrorMessage(errorMessage)
            }
        }
    }

    private fun setupListeners() {
        btnSearch.setOnClickListener {
            val cityCode = etCityCode.text.toString().trim()
            if (cityCode.isNotEmpty()) {
                fetchWeather(cityCode)
            } else {
                Toast.makeText(this, "请输入城市代码", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadDefaultWeather() {
        fetchWeather("110101") // 默认北京
    }

    private fun fetchWeather(cityCode: String) {
        // 直接从 strings.xml 获取 API Key（需要确保 strings.xml 文件存在）
        val apiKey = try {
            val packageName = packageName
            val resources = packageManager.getResourcesForApplication(packageName)
            val resId = resources.getIdentifier("gaode_api_key", "string", packageName)
            if (resId != 0) {
                resources.getString(resId)
            } else {
                "c77c3a12ac467698e6e9a2e94deec8a5" // 备用 API Key
            }
        } catch (e: Exception) {
            "c77c3a12ac467698e6e9a2e94deec8a5" // 备用 API Key
        }

        if (apiKey.isEmpty()) {
            Toast.makeText(this, "请配置 API Key", Toast.LENGTH_LONG).show()
            return
        }
        viewModel.fetchWeather(cityCode, apiKey)
    }

    private fun updateWeatherUI(weatherData: WeatherResponse) {
        val forecast = weatherData.forecasts.first()
        val todayCast = forecast.casts.first()

        // 显示当前天气卡片
        cardCurrentWeather.visibility = View.VISIBLE

        // 更新当前天气信息
        tvCity.text = "${forecast.province} ${forecast.city}"
        tvReportTime.text = "更新时间: ${forecast.reporttime}"
        tvWeatherCondition.text = todayCast.dayweather
        tvTemperature.text = "${todayCast.daytemp}°"
        tvHighTemp.text = "最高：${todayCast.daytemp}°"
        tvLowTemp.text = "最低：${todayCast.nighttemp}°"

        // 清空之前的预报
        llForecastContainer.removeAllViews()

        // 添加天气预报项
        forecast.casts.forEachIndexed { index, cast ->
            addForecastItem(index, cast)
        }
    }

    private fun addForecastItem(index: Int, cast: Cast) {
        // 创建天气预报项视图
        val cardView = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 8.dpToPx()
                marginStart = 2.dpToPx()
                marginEnd = 2.dpToPx()
            }
            radius = 12.dpToPx().toFloat()
            cardElevation = 2.dpToPx().toFloat()
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(16.dpToPx(), 16.dpToPx(), 16.dpToPx(), 16.dpToPx())
        }

        // 日期和星期
        val dateLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1.2f
            }
        }

        val tvDate = TextView(this).apply {
            text = when (index) {
                0 -> "今天"
                1 -> "明天"
                2 -> "后天"
                else -> cast.date.substring(5) // 显示月-日
            }
            textSize = 16f
            setTextColor(0xFF333333.toInt())
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        val tvWeek = TextView(this).apply {
            text = when (cast.week) {
                "1" -> "周一"
                "2" -> "周二"
                "3" -> "周三"
                "4" -> "周四"
                "5" -> "周五"
                "6" -> "周六"
                "7" -> "周日"
                else -> cast.week
            }
            textSize = 12f
            setTextColor(0xFF666666.toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 2.dpToPx()
            }
        }

        dateLayout.addView(tvDate)
        dateLayout.addView(tvWeek)
        contentLayout.addView(dateLayout)

        // 天气图标
        val tvWeatherIcon = TextView(this).apply {
            text = getWeatherIcon(cast.dayweather)
            textSize = 20f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 8.dpToPx()
                marginEnd = 8.dpToPx()
            }
        }
        contentLayout.addView(tvWeatherIcon)

        // 天气状况
        val tvWeather = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
            }
            text = cast.dayweather
            textSize = 14f
            setTextColor(0xFF333333.toInt())
            gravity = android.view.Gravity.CENTER
        }
        contentLayout.addView(tvWeather)

        // 温度
        val tvTemperature = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
            }
            text = "${cast.daytemp}°/${cast.nighttemp}°"
            textSize = 14f
            setTextColor(0xFF333333.toInt())
            gravity = android.view.Gravity.CENTER
        }
        contentLayout.addView(tvTemperature)

        // 风力
        val tvWind = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1.2f
            }
            text = "${cast.daywind} ${cast.daypower}级"
            textSize = 12f
            setTextColor(0xFF666666.toInt())
            gravity = android.view.Gravity.END
        }
        contentLayout.addView(tvWind)

        cardView.addView(contentLayout)
        llForecastContainer.addView(cardView)
    }

    private fun getWeatherIcon(weather: String): String {
        return when {
            weather.contains("晴") -> "☀️"
            weather.contains("云") || weather.contains("阴") -> "☁️"
            weather.contains("雨") -> "🌧️"
            weather.contains("雪") -> "❄️"
            weather.contains("雾") || weather.contains("霾") -> "🌫️"
            weather.contains("雷") -> "⛈️"
            else -> "🌤️"
        }
    }

    private fun showErrorMessage(errorMessage: String) {
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()

        // 清空UI显示错误状态
        cardCurrentWeather.visibility = View.GONE
        llForecastContainer.removeAllViews()

        // 显示错误信息
        val errorView = TextView(this).apply {
            text = errorMessage
            textSize = 16f
            setTextColor(0xFFFF4444.toInt())
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 100.dpToPx()
            }
        }

        llForecastContainer.addView(errorView)
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()
}