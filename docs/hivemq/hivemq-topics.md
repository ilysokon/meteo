# 1 MQTT Topics Ideas
    meteo/outdoor/measurements
        payload: {temperature: 0.5 °C, humidity: 78 %}
    meteo/bedroom/measurements
        payload: {temperature: 22.3 °C, humidity: 57 %, co2: 2665 ppm}
    meteo/babyroom/measurements
        payload: {temperature: 19.3 °C, humidity: 64 %, co2: 1634 ppm}
    meteo/livingroom/measurements
        payload: {temperature: 19.3 °C, humidity: 57 %, pressure: 775.9 mmHg, co2: 2665 ppm, noise: 60 db}

    meteo/measurements/units
        payload: {temperature: °C, humidity: %, pressure: mmHg, co2: ppm, noise: db}

# 2 MQTT Topics Ideas
## 2.1 Outdoor
    meteo/outdoor/measurements/temperature
        payload: 0.5
    meteo/outdoor/measurements/humidity
        payload: 70
## 2.2 Bedroom
    meteo/bedroom/measurements/temperature
        payload: 22.3
    meteo/bedroom/measurements/humidity
        payload: 57
    meteo/bedroom/measurements/co2
        payload: 2665
## 2.3 Babyroom
    meteo/babyroom/measurements/temperature
        payload: 19.3
    meteo/babyroom/measurements/humidity
        payload: 64
    meteo/babyroom/measurements/co2
        payload: 1634
## 2.4 Livingroom
    meteo/livingroom/measurements/temperature
        payload: 19.3
    meteo/livingroom/measurements/humidity
        payload: 57
    meteo/livingroom/measurements/pressure
        payload: 775.9
    meteo/livingroom/measurements/co2
        payload: 2665
    meteo/livingroom/measurements/noise
        payload: 60