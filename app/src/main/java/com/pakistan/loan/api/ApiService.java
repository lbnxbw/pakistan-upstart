package com.pakistan.loan.api;

import com.pakistan.loan.model.CalcutorQo;
import com.pakistan.loan.model.FeedbackListQo;
import com.pakistan.loan.model.FeedbackReadNumQo;
import com.pakistan.loan.model.GenerateRecordQo;
import com.pakistan.loan.model.GetIsEditUserInfoData;
import com.pakistan.loan.model.GetUserInfoData;
import com.pakistan.loan.model.HomeUploadData;
import com.pakistan.loan.model.IsPhoneQo;
import com.pakistan.loan.model.LoginQo;
import com.pakistan.loan.model.OrderListQo;
import com.pakistan.loan.model.PAppEvent;
import com.pakistan.loan.model.PayResult;
import com.pakistan.loan.model.QuotaMoneyQo;
import com.pakistan.loan.model.RegisterQo;
import com.pakistan.loan.model.LoginToken;
import com.pakistan.loan.model.CaptchaData;
import com.pakistan.loan.model.RepayData;
import com.pakistan.loan.model.ResubmitTheOrderQo;
import com.pakistan.loan.model.RiskControlData;
import com.pakistan.loan.model.SetEmailQo;
import com.pakistan.loan.model.SetPhoneQo;
import com.pakistan.loan.model.UpdateAvatarQo;
import com.pakistan.loan.model.VersionData;
import com.pakistan.loan.model.feedbackSubmitQo;
import com.pakistan.loan.model.PlaceAnOrderQo;
import com.pakistan.loan.model.getATickerQo;
import com.pakistan.loan.model.getContactUsQo;
import com.pakistan.loan.model.getDeviceInfoQo;
import com.pakistan.loan.model.IsAppAuthQo;
import com.pakistan.loan.model.openTheAppQo;
import com.pakistan.loan.model.payChannelData;
import com.pakistan.loan.model.ReportPermissionQo;
import com.pakistan.loan.model.RetrievePasswordQo;
import com.pakistan.loan.model.SaveIDCardInfoQo;
import com.pakistan.loan.model.UpdateGiaoGiaoQo;
import com.pakistan.loan.model.UpdatePasswordQo;
import com.pakistan.loan.model.UserMoneyData;
import com.pakistan.loan.model.phoneLoginQo;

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
    Call<ResultData<LoginToken>> retrievePassword(@Body RetrievePasswordQo retrievePasswordQo);

    @POST("info/updatePassword")
    Call<ResultData<LoginToken>> updatePassword(@Body UpdatePasswordQo updatePasswordQo);

    @POST("feedback/submit")
    Call<ResultData<Object>> feedbackSubmit(@Body feedbackSubmitQo feedbackSubmitQo);
    @Multipart
    @POST("home/upload")
    Call<ResultData<HomeUploadData>> homeUpload(@Part List<MultipartBody.Part> file);

    @POST("info/saveIDCardInfo")
    Call<ResultData<Object>> saveIDCardInfo(@Body SaveIDCardInfoQo saveIDCardInfoQo);
    @POST("order/placeAnOrder")
    Call<ResultData<Object>> placeAnOrder(@Body PlaceAnOrderQo placeAnOrder);

    @POST("info/updateInfo")
    Call<ResultData<Object>> updateInfo(@Body SaveIDCardInfoQo saveIDCardInfoQo);

    @POST("info/updateGiaoGiao")
    Call<ResultData<Object>> updateGiaoGiao(@Body UpdateGiaoGiaoQo updateGiaoGiaoQo);
    @POST("info/updateAvatar")
    Call<ResultData<Object>> updateAvatar(@Body UpdateAvatarQo UpdateAvatarQo);

    @GET("info/getInfo")
    Call<ResultData<GetUserInfoData>> getInfo();
    @GET("info/getQAList")
    Call<ResultData<Object>> getQAList(@Query("lang") String lang);
    @GET("user/captcha")
    Call<ResultData<CaptchaData>> captcha();

    @GET("info/saveUserInfoProgress")
    Call<ResultData<Object>> saveUserInfoProgress(@Query("progress") Integer progress);

    @GET("version/checkUpdates")
    Call<ResultData<VersionData>> checkUpdates(@Query("versionNum") Integer versionNum, @Query("appId") Integer appId);

    @GET("user/sendEmail")
    Call<ResultData<Object>> sendEmail(@Query("uuid") String uuid, @Query("captcha") String captcha, @Query("phone") String phone, @Query("channel") String channel, @Query("appId") Integer appId);

    @GET("info/verifyEmail")
    Call<ResultData<Object>> verifyEmail(@Query("phone") String phone,@Query("code") String code);

    @GET("home/getQuotaMoney")
    Call<ResultData<QuotaMoneyQo>> getQuotaMoney(@Query("phoneModel") String phoneModel);

    @GET("home/money")
    Call<ResultData<UserMoneyData>> userMoney(@Query("appId") Integer appId,@Query("phoneModel") String phoneModel);

    @GET("home/payChannel")
    Call<ResultData<List<payChannelData>>> payChannel();

    @GET("home/getIsEditUserInfo")
    Call<ResultData<GetIsEditUserInfoData>> getIsEditUserInfo(@Query("phoneModel") String phoneModel);

    @GET("order/getOrderList")
    Call<ResultData<List<OrderListQo>>> getOrderList();
    @GET("order/getRiskControl")
    Call<ResultData<RiskControlData>> getRiskControl();
    @GET("order/getOrderDetails")
    Call<ResultData<OrderListQo>> getOrderDetails(@Query("orderNo") String orderNo);

    @GET("order/rePayMoney")
    Call<ResultData<OrderListQo>> getRePayMoney();

    @POST("order/repayment")
    Call<ResultData<PayResult<RepayData>>> repayment(@Body PlaceAnOrderQo placeAnOrder);

    @GET("order/getDeviceInfo")
    Call<ResultData<getDeviceInfoQo>> getDeviceInfo(@Query("deviceId") String deviceId);

    @POST("info/insertEvent")
    Call<ResultData<getDeviceInfoQo>> insertEvent(@Body PAppEvent pAppEvent);

    @POST("info/updateRegistrationId")
    Call<ResultData<Object>> updateRegistrationId(@Body LoginQo loginQo);

    @POST("info/setPhone")
    Call<ResultData<Object>> setPhone(@Body SetPhoneQo setPhoneQo);

    @POST("info/setEmail")
    Call<ResultData<Object>> setEmail(@Body SetEmailQo setEmailQo);
    @GET("info/isPhone")
    Call<ResultData<IsPhoneQo>> isPhone();

    @GET("feedback/getFeedbackReadNum")
    Call<ResultData<FeedbackReadNumQo>> getFeedbackReadNum();

    @GET("feedback/getFeedbackList")
    Call<ResultData<List<FeedbackListQo>>> getFeedbackList();

    @GET("info/isAppAuth")
    Call<ResultData<IsAppAuthQo>> isAppAuth();

    @POST("info/reportPermission")
    Call<ResultData<Object>> reportPermission(@Body ReportPermissionQo reportPermissionQo);

    @POST("order/generateRecord")
    Call<ResultData<Object>> generateRecord(@Body GenerateRecordQo generateRecordQo);
    @GET("info/getContactUs")
    Call<ResultData<getContactUsQo>> getContactUs();

    @GET("home/getATicker")
    Call<ResultData<getATickerQo>> getATicker();

    @POST("user/phoneLogin")
    Call<ResultData<LoginToken>> phoneLogin(@Body phoneLoginQo phoneLoginQo);

    @POST("order/resubmitTheOrder")
    Call<ResultData<Object>> resubmitTheOrder(@Body ResubmitTheOrderQo resubmitTheOrderQo);

    @GET("user/getDisplayPermission")
    Call<ResultData<CalcutorQo>> getDisplayPermission();

    @POST("user/openTheApp")
    Call<ResultData<Object>> openTheApp(@Body openTheAppQo openTheAppQo);

    @GET("info/getAuthenticationLimit")
    Call<ResultData<Object>> getAuthenticationLimit();
}

