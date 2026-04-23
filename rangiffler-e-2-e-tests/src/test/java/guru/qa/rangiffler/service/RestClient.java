package guru.qa.rangiffler.service;

import guru.qa.rangiffler.api.core.ThreadSafeCookieStore;
import guru.qa.rangiffler.config.Config;
import io.qameta.allure.okhttp3.AllureOkHttp3;
import okhttp3.Interceptor;
import okhttp3.JavaNetCookieJar;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Converter;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.net.CookieManager;
import java.net.CookiePolicy;

@ParametersAreNonnullByDefault
public abstract class RestClient {

    protected static final Config CFG = Config.getInstance();

    private final OkHttpClient okHttpClient;
    private final Retrofit retrofit;

    public RestClient(String baseUrl) {
        this(baseUrl, JacksonConverterFactory.create(), false, null);
    }

    public RestClient(String baseUrl, HttpLoggingInterceptor.Level level) {
        this(baseUrl, false, JacksonConverterFactory.create(), level);
    }

    public RestClient(String baseUrl, boolean followRedirect) {
        this(baseUrl, JacksonConverterFactory.create(), followRedirect, null);
    }

    public RestClient(String baseUrl, boolean followRedirect, @Nullable Interceptor... interceptors) {
        this(baseUrl, JacksonConverterFactory.create(), followRedirect, interceptors);
    }

    public RestClient(String baseUrl, Converter.Factory converterFactory, boolean followRedirect, @Nullable Interceptor... interceptors) {
        final OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .followRedirects(followRedirect)
                .cookieJar(
                        new JavaNetCookieJar(
                                new CookieManager(
                                        ThreadSafeCookieStore.INSTANCE,
                                        CookiePolicy.ACCEPT_ALL
                                )
                        )
                );

        if (interceptors != null) {
            for (Interceptor interceptor : interceptors) {
                builder.addNetworkInterceptor(interceptor);
            }
        }

        builder.addNetworkInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC));
        builder.addNetworkInterceptor(new AllureOkHttp3()
                .setRequestTemplate("http-request.ftl")
                .setResponseTemplate("http-response.ftl"));

        this.okHttpClient = builder.build();
        this.retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(converterFactory)
                .client(okHttpClient)
                .build();
    }

    public RestClient(String baseUrl,
                      boolean followRedirect,
                      Converter.Factory converterFactory,
                      HttpLoggingInterceptor.Level level,
                      @Nullable Interceptor... interceptors) {
        final OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .followRedirects(followRedirect)
                .cookieJar(
                        new JavaNetCookieJar(
                                new CookieManager(
                                        ThreadSafeCookieStore.INSTANCE,
                                        CookiePolicy.ACCEPT_ALL
                                )
                        )
                );

        if (interceptors != null) {
            for (Interceptor interceptor : interceptors) {
                builder.addNetworkInterceptor(interceptor);
            }
        }

        builder.addNetworkInterceptor(new HttpLoggingInterceptor().setLevel(level));
        builder.addNetworkInterceptor(new AllureOkHttp3()
                .setRequestTemplate("http-request.ftl")
                .setResponseTemplate("http-response.ftl"));

        this.okHttpClient = builder.build();
        this.retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(converterFactory)
                .client(okHttpClient)
                .build();
    }

    @Nonnull
    public <T> T create(Class<T> serviceClass) {
        return retrofit.create(serviceClass);
    }
}