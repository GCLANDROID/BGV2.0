package com.geniusbgv.bgv.utility;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

/**
 * Created by Robert
 */

 public  interface RegistrationService {
    /*@Multipart
    @POST("/upload_multi_files/MultiUpload.php")
    Call<ResponseBody> uploadFile(@Part MultipartBody.Part file, @Part("name") RequestBody name);*/
    @Multipart
    @POST("ManagePostResidenceFeedback")
    Call<UploadObject> residenceFeedBackWithoutImage(@Part("Candidateid") String Candidateid, @Part("candidatecontactno") String candidatecontactno, @Part("candidaterelationship") String candidaterelationship, @Part("periodofsaty_from") String periodofsaty_from, @Part("periodofsaty_to") String periodofsaty_to, @Part("address") String address, @Part("policestation") String policestation, @Part("verifiername") String verifiername, @Part("verifieraddress") String verifieraddress, @Part("verifiercontactno") String verifiercontactno, @Part("IDProofType") String IDProofType, @Part("CreatedBy") String CreatedBy,@Part("residencetype") String residencetype,@Part("flag") String flag,@Part("ResidanceFeedbackId") String ResidanceFeedbackId,@Part("IDProofType_file_name") String IDProofType_file_name,@Part("verifiersignaturefile_name") String verifiersignaturefile_name,@Part("address_type") String address_type,@Part("status") String status,@Part("comments") String comments,@Part("operation") String operation);


    @Multipart
    @POST("ResidenceFeedbackbyCandidate")
    Call<UploadObject> residenceFeedBackDocImage(@Part MultipartBody.Part file,@Part("Candidateid") String Candidateid, @Part("candidatecontactno") String candidatecontactno, @Part("candidaterelationship") String candidaterelationship, @Part("periodofsaty_from") String periodofsaty_from, @Part("periodofsaty_to") String periodofsaty_to, @Part("address") String address, @Part("policestation") String policestation, @Part("verifiername") String verifiername, @Part("verifieraddress") String verifieraddress, @Part("verifiercontactno") String verifiercontactno, @Part("IDProofType") String IDProofType, @Part("CreatedBy") String CreatedBy,@Part("residencetype") String residencetype,@Part("flag") String flag,@Part("ResidanceFeedbackId") String ResidanceFeedbackId,@Part("IDProofType_file_name") String IDProofType_file_name,@Part("verifiersignaturefile_name") String verifiersignaturefile_name,@Part("address_type") String address_type,@Part("status") String status,@Part("comments") String comments,@Part("operation") String operation);



   @Multipart
   @POST("ResidenceFeedbackSupportingCandidate")
   Call<UploadObject> form2WithOneImage(@Part MultipartBody.Part file,@Part("Candidateid") String Candidateid, @Part("ResidanceFeedbackId") String ResidanceFeedbackId, @Part("latitude") String latitude,@Part("longitude") String longitude,@Part("img_1_name") String img_1_name,@Part("img_2_name") String img_2_name,@Part("img_3_name") String img_3_name,@Part("img_4_name") String img_4_name,@Part("img_5_name") String img_5_name,@Part("img_1") String img_1,@Part("img_2") String img_2,@Part("img_3") String img_3,@Part("img_4") String img_4,@Part("img_5") String img_5,@Part("ResidanceFeedbackAutoId")String ResidanceFeedbackAutoId,@Part("operation") String operation);

    @Multipart
    @POST("ResidenceFeedbackSupportingCandidate")
    Call<UploadObject> form2WithTwoImage(@Part MultipartBody.Part file,@Part MultipartBody.Part file1,@Part("Candidateid") String Candidateid, @Part("ResidanceFeedbackId") String ResidanceFeedbackId, @Part("latitude") String latitude,@Part("longitude") String longitude,@Part("img_1_name") String img_1_name,@Part("img_2_name") String img_2_name,@Part("img_3_name") String img_3_name,@Part("img_4_name") String img_4_name,@Part("img_5_name") String img_5_name,@Part("img_1") String img_1,@Part("img_2") String img_2,@Part("img_3") String img_3,@Part("img_4") String img_4,@Part("img_5") String img_5,@Part("ResidanceFeedbackAutoId") String ResidanceFeedbackAutoId,@Part("operation") String operation);


    @Multipart
    @POST("ResidenceFeedbackSupportingCandidate")
    Call<UploadObject> form2WithThreeImage(@Part MultipartBody.Part file,@Part MultipartBody.Part file1,@Part MultipartBody.Part file2,@Part("Candidateid") String Candidateid, @Part("ResidanceFeedbackId") String ResidanceFeedbackId, @Part("latitude") String latitude,@Part("longitude") String longitude,@Part("img_1_name") String img_1_name,@Part("img_2_name") String img_2_name,@Part("img_3_name") String img_3_name,@Part("img_4_name") String img_4_name,@Part("img_5_name") String img_5_name,@Part("img_1") String img_1,@Part("img_2") String img_2,@Part("img_3") String img_3,@Part("img_4") String img_4,@Part("img_5") String img_5,@Part("ResidanceFeedbackAutoId") String ResidanceFeedbackAutoId,@Part("operation") String operation);



    @Multipart
    @POST("ManagePostResidenceFeedbackSupportingUpload")
    Call<UploadObject> form2WithFourImage(@Part MultipartBody.Part file,@Part MultipartBody.Part file1,@Part MultipartBody.Part file2,@Part MultipartBody.Part file3,@Part("Candidateid") String Candidateid, @Part("ResidanceFeedbackId") String ResidanceFeedbackId, @Part("latitude") String latitude,@Part("longitude") String longitude,@Part("img_1_name") String img_1_name,@Part("img_2_name") String img_2_name,@Part("img_3_name") String img_3_name,@Part("img_4_name") String img_4_name,@Part("img_5_name") String img_5_name,@Part("img_1") String img_1,@Part("img_2") String img_2,@Part("img_3") String img_3,@Part("img_4") String img_4,@Part("img_5") String img_5,@Part("ResidanceFeedbackAutoId") String ResidanceFeedbackAutoId,@Part("operation") String operation);

    @Multipart
    @POST("ManagePostResidenceFeedbackSupportingUpload")
    Call<UploadObject> form2WithFiveImage(@Part MultipartBody.Part file,@Part MultipartBody.Part file1,@Part MultipartBody.Part file2,@Part MultipartBody.Part file3,@Part MultipartBody.Part file4,@Part("Candidateid") String Candidateid, @Part("ResidanceFeedbackId") String ResidanceFeedbackId, @Part("latitude") String latitude,@Part("longitude") String longitude,@Part("img_1_name") String img_1_name,@Part("img_2_name") String img_2_name,@Part("img_3_name") String img_3_name,@Part("img_4_name") String img_4_name,@Part("img_5_name") String img_5_name,@Part("img_1") String img_1,@Part("img_2") String img_2,@Part("img_3") String img_3,@Part("img_4") String img_4,@Part("img_5") String img_5,@Part("ResidanceFeedbackAutoId") String ResidanceFeedbackAutoId,@Part("operation") String operation);




    @Multipart
    @POST("ManagePostResidenceFeedback")
    Call<UploadObject> residenceFeedBackBothImage(@Part MultipartBody.Part file,@Part MultipartBody.Part file1,@Part("Candidateid") String Candidateid, @Part("candidatecontactno") String candidatecontactno, @Part("candidaterelationship") String candidaterelationship, @Part("periodofsaty_from") String periodofsaty_from, @Part("periodofsaty_to") String periodofsaty_to, @Part("address") String address, @Part("policestation") String policestation, @Part("verifiername") String verifiername, @Part("verifieraddress") String verifieraddress, @Part("verifiercontactno") String verifiercontactno, @Part("IDProofType") String IDProofType, @Part("CreatedBy") String CreatedBy,@Part("residencetype") String residencetype,@Part("flag") String flag,@Part("ResidanceFeedbackId") String ResidanceFeedbackId,@Part("IDProofType_file_name") String IDProofType_file_name,@Part("verifiersignaturefile_name") String verifiersignaturefile_name,@Part("address_type") String address_type,@Part("status") String status,@Part("comments") String comments,@Part("operation") String operation);



    @Multipart
    @POST("ManagePostResidenceFeedbackPhase2")
    Call<UploadObject> nominee(@Part("Candidateid") String Candidateid, @Part("ResidanceFeedbackId") String ResidanceFeedbackId, @Part("fathers_name") String fathers_name, @Part("mothers_name") String mothers_name, @Part("brothers_name") String brothers_name, @Part("sisters_name") String sisters_name, @Part("spouse_name") String spouse_name, @Part("son_daughter_name1") String son_daughter_name1, @Part("son_daughter_name2") String son_daughter_name2, @Part("fathers_prof") String fathers_prof, @Part("mothers_prof") String mothers_prof, @Part("brothers_prof") String brothers_prof,@Part("sisters_prof") String sisters_prof,@Part("son_daughter_prof2") String son_daughter_prof2,@Part("spouse_prof") String spouse_prof,@Part("son_daughter_prof1") String son_daughter_prof1,@Part("comments") String comments,@Part("ActiveBearer") String ActiveBearer,@Part("PoliticalHistory") String PoliticalHistory,@Part("PolpartyHouse") String PolpartyHouse,@Part("SocialActivity") String SocialActivity,@Part("QuestionableActivity") String QuestionableActivity,@Part("AuthorityAction") String AuthorityAction,@Part("LinkPolitical") String LinkPolitical);




    @Multipart
    @POST("ManageClientFeedback")
    Call<UploadObject> postwithimageanswer(@Part("Answer") String Answer, @Part("UserId") String UserId, @Part("ClientID") String ClientID,   @Part("CPName") String CPName, @Part("CPPhone") String CPPhone, @Part("CPEmailId") String CPEmailId,  @Part("Remarks") String Remarks, @Part("Longitude") String Longitude, @Part("Latitude") String Latitude, @Part("Address") String Address, @Part MultipartBody.Part file, @Part("ClientName") String ClientName,@Part("signature") String signature);
}
