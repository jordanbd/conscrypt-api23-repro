package com.example.conscryptrepro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.net.URL;
import java.security.KeyStore;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import org.conscrypt.Conscrypt;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ConscryptSslContextTest {

    @Test
    public void conscryptIsAvailable() {
        assertTrue(Conscrypt.isAvailable());
    }

    @Test
    public void initWithDefaultTrustManagers() throws Exception {
        SSLContext context = SSLContext.getInstance("TLS", Conscrypt.newProvider());

        context.init(null, null, null);
    }

    @Test
    public void initWithPlatformTrustManagers() throws Exception {
        TrustManagerFactory factory =
                TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init((KeyStore) null);
        SSLContext context = SSLContext.getInstance("TLS", Conscrypt.newProvider());

        context.init(null, factory.getTrustManagers(), null);
    }

    @Test
    public void handshakeWithConscrypt() throws Exception {
        TrustManagerFactory factory =
                TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init((KeyStore) null);
        SSLContext context = SSLContext.getInstance("TLS", Conscrypt.newProvider());
        context.init(null, factory.getTrustManagers(), null);

        HttpsURLConnection connection =
                (HttpsURLConnection) new URL("https://www.google.com/").openConnection();
        connection.setSSLSocketFactory(context.getSocketFactory());
        try {
            assertEquals(200, connection.getResponseCode());
        } finally {
            connection.disconnect();
        }
    }
}
