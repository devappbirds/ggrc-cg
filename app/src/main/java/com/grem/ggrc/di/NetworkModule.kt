package com.grem.ggrc.di


import android.content.Context
import com.grem.ggrc.api.ApiInterface
import com.grem.ggrc.api.GremInterceptor
import com.grem.ggrc.utils.SerializableAsNullConverter
import com.google.gson.GsonBuilder
import com.grem.ggrc.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    fun provideRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit {


        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(
                GsonConverterFactory.create(
                    GsonBuilder().registerTypeAdapterFactory(
                        SerializableAsNullConverter()
                    ).create()
                )
            )
            .build()
    }

    @Provides
    fun provideOkHttpClient(
       @ApplicationContext context : Context
    ): OkHttpClient {


        val builder = OkHttpClient.Builder()

        builder.writeTimeout(60, TimeUnit.SECONDS)
        builder.readTimeout(60, TimeUnit.SECONDS)
        builder.connectTimeout(60, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            //show logs only in debug version
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                setLevel(HttpLoggingInterceptor.Level.BODY)
            })
        }

        builder.addInterceptor(GremInterceptor(context))


        return builder.build()

    }

    @Provides
    fun provideApi(retrofit: Retrofit): ApiInterface = retrofit.create(ApiInterface::class.java)

}