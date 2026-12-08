package dev.nyawit.domain.weather

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherConditionTest {

    @Test
    fun `maps WMO codes into high-level weather conditions`() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromWmoCode(0))
        assertEquals(WeatherCondition.CLOUDY, WeatherCondition.fromWmoCode(3))
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromWmoCode(45))
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromWmoCode(61))
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromWmoCode(73))
        assertEquals(WeatherCondition.STORM, WeatherCondition.fromWmoCode(95))
    }
}
