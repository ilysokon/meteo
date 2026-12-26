mosquitto_sub \
-h 192.168.2.82 \
-p 31883 \
-t 'meteo/outdoor/measurements/+' \
-F '%t %x'

kubectl run mqtt-spy -it --rm \
--image=hivemq/mqtt-cli:latest \
--restart=Never -n hivemq \
-- sub \
-h hivemq-hivemq-platform-mqtt-1883.hivemq.svc.cluster.local \
-p 1883 \
-t "meteo/#" \
-V 5
