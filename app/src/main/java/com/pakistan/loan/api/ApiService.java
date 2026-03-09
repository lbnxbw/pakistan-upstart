package com.pakistan.loan.api;

import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.VersionData;

import java.math.BigDecimal;
import java.util.List;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @POST("user/login")
    Call<ResultData<LoginToken>> login(@Body LoginQo loginQo);

    @POST("user/register")
    Call<ResultData<Object>> register(@Body RegisterQo loginQo);

    @GET("info/getInfo")
    Call<ResultData<Object>> getInfo(@Query("id") Integer id);

    @GET("user/captcha")
    Call<ResultData<CaptchaData>> captcha();
// @Header("token") String token
    @GET("version/checkUpdates")
    Call<ResultData<VersionData>> checkUpdates(@Query("versionNum") Integer versionNum, @Query("appId") Integer appId);

    @GET("user/sendEmail")
    Call<ResultData<Object>> sendEmail(@Query("uuid") String uuid, @Query("captcha") String captcha, @Query("email") String email);
}

