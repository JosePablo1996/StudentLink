package com.example.studentlink.data.api

import com.example.studentlink.data.models.Student
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/usuarios")
    suspend fun getStudents(): Response<List<Student>>

    @GET("api/usuarios/{id}")
    suspend fun getStudentById(@Path("id") id: Long): Response<Student>

    @Multipart
    @POST("api/usuarios")
    suspend fun createStudent(
        @Part("nombre") nombre: RequestBody,
        @Part("email") email: RequestBody,
        @Part("telefono") telefono: RequestBody,
        @Part foto: MultipartBody.Part? = null
    ): Response<Student>

    @Multipart
    @PUT("api/usuarios/{id}")
    suspend fun updateStudent(
        @Path("id") id: Long,
        @Part("nombre") nombre: RequestBody,
        @Part("email") email: RequestBody,
        @Part("telefono") telefono: RequestBody,
        @Part foto: MultipartBody.Part? = null
    ): Response<Student>

    @DELETE("api/usuarios/{id}")
    suspend fun deleteStudent(@Path("id") id: Long): Response<Void>
}