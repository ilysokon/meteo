https://app.hivemq.com/get-broker/deploy?license_id=9ba026c4-f2aa-450c-a8a1-a28d453fabb6

# 1. Install HiveMQ Platform Operator

## Add the HiveMQ Helm repository to your local Helm setup
    helm repo add hivemq https://hivemq.github.io/helm-charts && \
    helm repo update && \

        ### Install HiveMQ platform operator
            helm install hivemq-platform-operator hivemq/hivemq-platform-operator --create-namespace -n hivemq-platform-operator

# 2. Install Broker
    helm install hivemq-platform hivemq/hivemq-platform --create-namespace --set-string config.platformLicense.licenseKey='8VXBNE-6611164E-6DFF-4905-9E1A-42C010A7BE79' --set dataIntelligence.clustering.enabled=true --set dataIntelligence.clustering.initialMemberCount=2 -n hivemq --wait
    
    The command switches Data Intelligence on for the platform pods. Requires HiveMQ Platform Helm chart 0.3.0 or later.
    
    For additional setup options, see our configuration guide.
    
    To reach the platform from your machine, create a port-forward:
    kubectl port-forward svc/hivemq-hivemq-platform-cc-8080 8080 -n hivemq
    
    The Control Center is then at http://localhost:8080 (default login admin / hivemq).
    
    To connect MQTT clients, forward the MQTT service too, in a second terminal:
    
    kubectl port-forward svc/hivemq-hivemq-platform-mqtt-1883 1883 -n hivemq
    
    Clients can then connect on localhost:1883.
    
# 3. Install HiveMQ Enterprise Edition Results
        helm repo add hivemq https://hivemq.github.io/helm-charts && \
        helm repo update && \
            > helm install hivemq-platform-operator hivemq/hivemq-platform-operator --create-namespace -n hivemq-platform-operator
            "hivemq" has been added to your repositories
            Hang tight while we grab the latest from your chart repositories...
            ...Successfully got an update from the "coredns" chart repository
            ...Successfully got an update from the "hivemq" chart repository
            Update Complete. вЋ€Happy Helming!вЋ€
            NAME: hivemq-platform-operator
            LAST DEPLOYED: Sat Dec  5 12:32:24 2026
            NAMESPACE: hivemq-platform-operator
            STATUS: deployed
            REVISION: 1
            TEST SUITE: None
            NOTES:
            -----
            HiveMQ Platform Operator release "hivemq-platform-operator" installed in namespace "hivemq-platform-operator"
            
            Documentation can be found here: https://docs.hivemq.com/hivemq-platform-operator/index.html
    -----
        explorer@explorer-4:~$ helm install hivemq-platform hivemq/hivemq-platform --create-namespace --set-string config.platformLicense.licenseKey='8VXBNE-6611164E-6DFF-4905-9E1A-42C010A7BE79' --set dataIntelligence.clustering.enabled=true --set dataIntelligence.clustering.initialMemberCount=2 -n hivemq --wait
        NAME: hivemq-platform
        LAST DEPLOYED: Sat Dec  5 12:33:01 2026
        NAMESPACE: hivemq
        STATUS: deployed
        REVISION: 1
        NOTES:
        -----
        HiveMQ Platform release "hivemq-platform" installed in namespace "hivemq"
        
        Documentation can be found here: https://docs.hivemq.com/hivemq-platform-operator/index.html
    -----

# 4. Check pods
kubectl get pod -o=custom-columns=NODE:.spec.nodeName,NAME:.metadata.name --all-namespaces -o wide
NAMESPACE                  NAME                                                              READY   STATUS    RESTARTS       AGE    IP              NODE         NOMINATED NODE   READINESS GATES
hivemq-platform-operator   hivemq-hivemq-platform-operator-64948686f9-2tl2t                  1/1     Running   0              12m    172.16.242.45   explorer-6   <none>           <none>
hivemq                     hivemq-platform-0                                                 1/1     Running   0              12m    172.16.35.156   explorer-7   <none>           <none>
hivemq                     hivemq-platform-1                                                 1/1     Running   0              10m    172.16.242.48   explorer-6   <none>           <none> 

# 5. Check services
kubectl get svc -n hivemq
get svc -n hivemq
NAME                                  TYPE        CLUSTER-IP       EXTERNAL-IP   PORT(S)    AGE
hivemq-hivemq-platform-cc-8080        ClusterIP   10.102.73.190    <none>        8080/TCP   20m
hivemq-hivemq-platform-cluster        ClusterIP   None             <none>        <none>     20m
hivemq-hivemq-platform-metrics-9399   ClusterIP   10.111.226.194   <none>        9399/TCP   20m
hivemq-hivemq-platform-mqtt-1883      ClusterIP   10.101.197.233   <none>        1883/TCP   20m

# 6 access hivemq
    kubectl port-forward svc/hivemq-hivemq-platform-cc-8080 8080 -n hivemq
    http://localhost:8080

    To connect MQTT clients, forward the MQTT service too, in a second terminal:
    kubectl port-forward svc/hivemq-hivemq-platform-mqtt-1883 1883 -n hivemq

# 7 hivemq license key details:
    kubectl get secret -n hivemq
    NAME                                    TYPE                 DATA   AGE
    sh.helm.release.v1.hivemq-platform.v1   helm.sh/release.v1   1      7h48m
        
        That confirms it — the Helm chart stored everything (including the license key) inside the Helm release secret (sh.helm.release.v1.hivemq-platform.v1), 
        not as a separate Kubernetes Secret. This is normal when using --set-string directly.

    This means to update the license key, you simply use helm upgrade — no Secret manipulation needed at all:
        helm upgrade hivemq-platform hivemq/hivemq-platform \
        -n hivemq \
        --reuse-values \
        --set-string config.platformLicense.licenseKey='YOUR-NEW-LICENSE-KEY'

    That's it. The operator will handle the rolling restart automatically.

    To confirm your current license key is set correctly right now: 
    on explorer-4:
        helm get values hivemq-platform -n hivemq
            USER-SUPPLIED VALUES:
            config:
                platformLicense:
                    licenseKey: 8VXBNE-6611164E-6DFF-4905-9E1A-42C010A7BE79
            dataIntelligence:
                clustering:
                    enabled: true
                    initialMemberCount: 2
## 7.1 Get New Free License Key
    To Get a New Free License Key
    You can get a new one directly from the HiveMQ Platform console — no credit card needed:

    Go to Connect in the platform
    Click Get Broker
    A new Lab license key is issued immediately
    Apply it with helm upgrade:
```yaml
        helm upgrade hivemq-platform hivemq/hivemq-platform \
        -n hivemq \
        --reuse-values \
        --set-string config.platformLicense.licenseKey='YOUR-NEW-LAB-KEY'
```  
