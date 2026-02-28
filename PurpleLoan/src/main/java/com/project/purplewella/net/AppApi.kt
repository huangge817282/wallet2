package com.project.purplewella.net

import com.project.purplewella.app.api
import com.project.purplewella.bean.ApiResponse
import com.project.purplewella.bean.ContactResult
import com.project.purplewella.bean.CurrentOrder
import com.project.purplewella.bean.LanguageSetting
import com.project.purplewella.bean.OrderList
import com.project.purplewella.bean.PayChannel
import com.project.purplewella.bean.PayDetailEntity
import com.project.purplewella.bean.RepayDetail
import com.project.lib.util.MimeUtils
import io.reactivex.rxjava3.core.Observable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.http.*
import java.io.File

interface AppApi {

    /**
     * 用户登录
     */
    @FormUrlEncoded
    @POST("Index/ajaxSignIn")
    fun login(
        @Field("username") username: String,
        @Field("password") password: String
//    ): Observable<ApiResponse<SignInResult>>
    ): Observable<ApiResponse<String>>

    /**
     * 用户退出
     */
    @GET("Index/ajaxLogOut")
    fun logout(): Observable<Any>

    /**
     * 客服
     */
    @GET("Index/contact")
    fun contact(): Observable<ApiResponse<ContactResult>>

    /**
     * 语言
     */
    @POST("Index/languages")
    fun getLanguage(): Observable<LanguageSetting>

    /**
     * 贷款确认
     */
    @GET("Index/ajaxApply")
    fun applyConfirm(): Observable<Any>

    /**
     * 当前借款订单
     */
    @GET("Repay/loans")
    fun currentOrder(): Observable<CurrentOrder>

//    /**
//     * 获取支付链接
//     */
//    @GET("Repay/payUrl")
//    fun getPayLink(@Query("oid") oid: String): Observable<String>

    /**
     * 支付方式 target
     */
    @POST("Index/settarget")
    fun getPayChannel(): Observable<PayChannel>

    /**
     * 获取支付链接
     */
    @FormUrlEncoded
    @POST("Repay/payUrl")
    fun queryPayLink(@Field("oid") oid: String): Observable<ApiResponse<String>>

    /**
     * 借款账单
     */
    @FormUrlEncoded
    @POST("Repay/orders")
    fun orders(
        @Field("page") page: Int,
        @Field("pageSize") pageSize: Int = 100
    ): Observable<OrderList>

    /**
     * 贷款延期
     */
    @FormUrlEncoded
    @POST("Repay/ajaxDelay")
    fun delay(@Field("oid") oid: String): Observable<String>

    /**
     * 贷款延期
     */
    @POST("Loan/reLoan")
    fun reLoan(): Observable<String>

    /**
     * 上传图片
     */
    @Multipart
    @POST("Info/ajaxUpload")
    fun uploadFileSync(
        @Part file: MultipartBody.Part,
        @PartMap params: Map<String, RequestBody>
    ): Call<String>

    /**
     *
     * 上传图片
     */
    @Multipart
    @POST("Info/ajaxUpload")
    fun uploadFile(
        @Part file: MultipartBody.Part,
        @PartMap params: Map<String, @JvmSuppressWildcards RequestBody>
    ): Observable<ApiResponse<String>>

    /**
     * 提交feedback反馈
     */
    @FormUrlEncoded
    @POST("Feedback/ajaxCreate")
    fun feedback(
        @Field("comments") comments: String,
        @Field("contact") contact: String,
        @Field("attachments") attachments: String? = null
    ): Observable<ApiResponse<String>>

    //    /**
//     * 批量添加通讯录
//     */
    @FormUrlEncoded
    @POST("Contact/ajaxPush")
    fun push(
        @Field("contacts") contacts: List<String>,
        @Field("name") name: String,
        @Field("phone") phone: String,
        @Field("relate") relate: String
    ): Observable<String>

    /**
     * 提交付款证明
     * oid 订单id string Y 字段
     * utr utr单号 string N
     * utr_image utr图⽚ string N
     * repay_image 付款图⽚ string N
     *
     * 返回体 {"info":"Successful","status":1,"url":""}
     */
    @FormUrlEncoded
    @POST("Repay/repayProof")
    fun repayProof(
        @Field("oid") oid: String,
        @Field("utr") utr: String,
        @Field("repay_image") repayImage: String? = null
    ): Observable<ApiResponse<String>>

    /**
     * 还款待支付详情
     */
    @FormUrlEncoded
    @POST("Repay/loanDetail")
    fun repayDetail(@Field("oid") oid: String): Observable<RepayDetail>

    /**
     * 还款延期待支付详情
     */
    @FormUrlEncoded
    @POST("Repay/loanDelay")
    fun delayRepayDetail(@Field("oid") oid: String): Observable<RepayDetail>

    /**
     * 支付前，获取一个支付的 请求接口
     * paytype ⽀付⽅式 string Y 1为 pst，2为 paycash
     */
    @FormUrlEncoded
    @POST("Repay/payData")
    fun getPayUrl(@Field("oid") oid: String? = null): Observable<ApiResponse<String>>

    @FormUrlEncoded
    @POST("Repay/delayTransf")
    fun getDelayPayUrl(@Field("oid") oid: String? = null): Observable<ApiResponse<String>>

    /**
     * 支付
     */
    @FormUrlEncoded
    @POST("Repay/payTransf")
    fun payTransf(
        @Field("paytype") paytype: String? = null,
        @Field("url") url: String? = null
    ): Observable<ApiResponse<PayDetailEntity>>


    companion object {
        @Throws(Exception::class)
        fun uploadFile2ServerObservable(
            file: File,
            fileName: String? = null
        ): Observable<ApiResponse<String>> {
//            if (!FileUtils.isFileExists(file)) {
//                return null
//            }
            val beginIndex = file.name.lastIndexOf(".")
            val uploadFileName = fileName ?: (System.currentTimeMillis()
                .toString() + (if (beginIndex < 0) "" else file.name.substring(beginIndex)))

            return api().uploadFile(
                MultipartBody.Part.createFormData(
                    "file",
                    uploadFileName,
                    file.asRequestBody(MimeUtils.getMimeType(file.path).toMediaType())
                ),
                mutableMapOf(
                    Pair("fileName", "file".toRequestBody("multipart/form-data".toMediaType()))
                )
            )
        }
    }
}