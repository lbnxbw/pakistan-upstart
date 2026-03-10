package com.pakistan.loan.api;

import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.retrievePasswordQo;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {
    @POST("user/login")
    Call<ResultData<LoginToken>> login(@Body LoginQo loginQo);

    @POST("user/registered")
    Call<ResultData<LoginToken>> register(@Body RegisterQo RegisterQo);

    @POST("user/retrievePassword")
    Call<ResultData<LoginToken>> retrievePassword(@Body retrievePasswordQo retrievePasswordQo);

    @GET("info/getInfo")
    Call<ResultData<Object>> getInfo(@Query("id") Integer id);

    @GET("user/captcha")
    Call<ResultData<CaptchaData>> captcha();
// @Header("token") String token
    @GET("version/checkUpdates")
    Call<ResultData<VersionData>> checkUpdates(@Query("versionNum") Integer versionNum, @Query("appId") Integer appId);

    @GET("user/sendEmail")
    Call<ResultData<Object>> sendEmail(@Query("uuid") String uuid, @Query("captcha") String captcha, @Query("email") String email);

    @GET("home/getQuotaMoney")
    Call<ResultData<Object>> getQuotaMoney(@Query("uuid") String uuid);
}

