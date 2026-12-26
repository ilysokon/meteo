curl -G "https://api.netatmo.com/api/getmeasure" \
  -H "Authorization: Bearer 61ec5c9e06cc231aa74e2978|d5836836e2cea53f19f1421c8fdecd8c" \
  --data-urlencode "device_id=70:ee:50:84:33:6a" \
  --data-urlencode "scale=max" \
  --data-urlencode "type=Temperature,CO2,Humidity,Pressure,Noise" \
  --data-urlencode "date_end=last" \
  --data-urlencode "limit=1" \
  --data-urlencode "optimize=false" \
  --data-urlencode "real_time=true" \

curl -G "https://api.netatmo.com/api/getmeasure?device_id=70:ee:50:84:33:6a&scale=max&type=Temperature,CO2,Humidity,Pressure,Noise&date_end=last&limit=1&optimize=false&real_time=true" -H "Authorization: Bearer 61ec5c9e06cc231aa74e2978|0dec06caadcc55e5686dfcba73de3bc5"
{"body":{"1798281218":[18.6,1917,65,1028.9,46]},"status":"ok","time_exec":0.09309005737304688,"time_server":1798281555}%

curl -G "https://api.netatmo.com/api/getmeasure?device_id=70:ee:50:84:33:6a&scale=max&type=Temperature&date_end=last&limit=1&optimize=false&real_time=true" -H "Authorization: Bearer 61ec5c9e06cc231aa74e2978|0dec06caadcc55e5686dfcba73de3bc5"
