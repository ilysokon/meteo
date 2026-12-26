mosquitto_sub \
-h 192.168.2.82 \
-p 31883 \
-t 'meteo/outdoor/measurements/+' \
-F '%t %x'
