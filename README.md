# Conscrypt 2.10.0 on Android API 21-23

Conscrypt 2.10.0 throws `NoClassDefFoundError` from `SSLContext.init` on Android 5.0 to 6.0
(API 21-23). 2.9.0 works on the same devices.

`ConscryptEngineSocket$DelegatingTrustManager`, new in 2.10.0, extends
`javax.net.ssl.X509ExtendedTrustManager`. Android added that class in API 24, so the class can't
be resolved on API 21-23. `SSLParametersImpl.<init>` reaches it through
`getNetworkSecurityPolicyMethod` → `unwrapTrustManager` on every `init`, whichever trust managers
are passed.

## Run it

You need an API 21, 22 or 23 device or emulator, plus JDK 17 or later and the Android SDK.

```bash
./gradlew connectedDebugAndroidTest
```

To compare with 2.9.0:

```bash
./gradlew connectedDebugAndroidTest -PconscryptVersion=2.9.0
```

## Results

| Device               | 2.9.0      | 2.10.0                          |
| -------------------- | ---------- | ------------------------------- |
| API 23 emulator (6.0) | 4/4 pass  | 3/4 fail with `NoClassDefFoundError` |
| API 28 emulator (9)   | 4/4 pass  | 4/4 pass                        |

```
java.lang.NoClassDefFoundError: org.conscrypt.ConscryptEngineSocket$DelegatingTrustManager
at org.conscrypt.SSLParametersImpl.unwrapTrustManager(SSLParametersImpl.java:265)
at org.conscrypt.SSLParametersImpl.getNetworkSecurityPolicyMethod(SSLParametersImpl.java:272)
at org.conscrypt.SSLParametersImpl.<init>(SSLParametersImpl.java:174)
at org.conscrypt.OpenSSLContextImpl.engineInit(OpenSSLContextImpl.java:115)
at javax.net.ssl.SSLContext.init(SSLContext.java:349)
at com.example.conscryptrepro.ConscryptSslContextTest.initWithPlatformTrustManagers(ConscryptSslContextTest.java:38)
```

The tests are in
[`ConscryptSslContextTest.java`](app/src/androidTest/java/com/example/conscryptrepro/ConscryptSslContextTest.java).
