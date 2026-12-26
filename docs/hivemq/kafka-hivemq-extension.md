# Step 1 — Create your config.xml
Write your Kafka extension config (example with SCRAM-SHA256 auth, adjust to your setup):
```yaml
<?xml version="1.0" encoding="UTF-8" ?>
<kafka-configuration xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                     xsi:noNamespaceSchemaLocation="config.xsd">
    <kafka-clusters>
        <kafka-cluster>
            <id>cluster01</id>
            <bootstrap-servers>your-kafka-service:9092</bootstrap-servers>
            <authentication>
                <scram-sha256>
                    <username>user1</username>
                    <password>your-password</password>
                </scram-sha256>
            </authentication>
        </kafka-cluster>
    </kafka-clusters>

    <mqtt-to-kafka-mappings>
        <mqtt-to-kafka-mapping>
            <id>mapping01</id>
            <cluster-id>cluster01</cluster-id>
            <mqtt-topic-filters>
                <mqtt-topic-filter>data/#</mqtt-topic-filter>
            </mqtt-topic-filters>
            <kafka-topic>your-kafka-topic</kafka-topic>
        </mqtt-to-kafka-mapping>
    </mqtt-to-kafka-mappings>
</kafka-configuration>

```
# Step 2 — Create a Kubernetes ConfigMap from the config file
```yaml
kubectl create configmap kafka-config \
  --from-file=config.xml \
  -n <your-hivemq-namespace>

```
# Step 3 — Update your platform-values.yaml
Add the Kafka extension block to your Helm values:
```yaml
extensions:
  - name: hivemq-kafka-extension
    extensionUri: preinstalled
    enabled: true
    supportsHotReload: true
    configMapName: "kafka-config"

```

If you're using custom transformers (JAR files), also add:
```yaml
additionalVolumes:
  - type: configMap
    name: kafka-transformers
    path: /opt/hivemq/extensions/hivemq-kafka-extension/customizations

```

# Step 4 — Apply with Helm
```yaml
helm upgrade --install hivemq hivemq/hivemq-platform \
  -f platform-values.yaml \
  -n <your-hivemq-namespace>

```

# Step 5 — Verify
```yaml
kubectl get pods -n <your-hivemq-namespace>

```

Check the logs for successful extension startup:
```yaml
kubectl logs <pod-name> -n <your-hivemq-namespace> | grep -i kafka

```
After a successful start, the Kafka dashboard will appear in the HiveMQ Control Center under Integrations.

# Notes
Under the Free Lab license, the Kafka extension (and all other enterprise extensions) are included without a separate .elic file — they run automatically, but with a 5-hour runtime limit per session.

```text
No .elic File Needed on Lab

With a Lab license, enterprise extensions like the Kafka extension start automatically with a built-in 5-hour trial license. 
No .elic file is needed — but every 5 hours the extension stops and requires a broker restart to get another 5-hour window.

```
