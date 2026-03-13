package com.pakistan.loan.api;

import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.feedbackSubmitQo;
import com.pakistan.loan.model.retrievePasswordQo;
import com.pakistan.loan.model.saveIDCardInfoQo;
import com.pakistan.loan.model.updatePasswordQo;
import com.pakistan.loan.model.OrderDetailsQo;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {
    @POST("user/login")
    Call<ResultData<LoginToken>> login(@Body LoginQo loginQo);

    @POST("user/registered")
    Call<ResultData<LoginToken>> register(@Body RegisterQo RegisterQo);

    @POST("user/retrievePassword")
    Call<ResultData<LoginToken>> retrievePassword(@Body retrievePasswordQo retrievePasswordQo);

    @POST("info/updatePassword")
    Call<ResultData<LoginToken>> updatePassword(@Body updatePasswordQo updatePasswordQo);

    @POST("feedback/submit")
    Call<ResultData<Object>> feedbackSubmit(@Body feedbackSubmitQo feedbackSubmitQo);

    @Multipart
    @POST("home/upload")
    Call<ResultData<HomeUploadData>> homeUpload(@Part MultipartBody.Part file);

    @POST("info/saveIDCardInfo")
    Call<ResultData<Object>> saveIDCardInfo(@Body saveIDCardInfoQo saveIDCardInfoQo);

    @GET("info/getInfo")
    Call<ResultData<GetUserInfoData>> getInfo();

    @GET("info/getQAList")
    Call<ResultData<Object>> getQAList(@Query("lang") String lang);

    @GET("user/captcha")
    Call<ResultData<CaptchaData>> captcha();

    // @Header("token") String token
    @GET("version/checkUpdates")
    Call<ResultData<VersionData>> checkUpdates(@Query("versionNum") Integer versionNum, @Query("appId") Integer appId);

    @GET("user/sendEmail")
    Call<ResultData<Object>> sendEmail(@Query("uuid") String uuid, @Query("captcha") String captcha, @Query("email") String email);

    @GET("home/getQuotaMoney")
    Call<ResultData<QuotaMoneyQo>> getQuotaMoney();

    //    订单
    @GET("order/getOrderList")
    Call<ResultData<List<OrderListQo>>> getOrderList();

    @GET("order/getOrderDetails")
    Call<ResultData<OrderDetailsQo>> orderDetail(@Query("orderNo") String orderNo);
}


