package rs.nikola.doservice.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import rs.nikola.doservice.model.Task;

public interface TaskService {

    @GET("tasks")
    Call<List<Task>> getAllTasks(@Header("Authorization") String credentials);
    @GET("tasks/edit/{id}")
    Call<Task> getTaskById(@Path("id") Long id, @Header("Authorization") String authHeader);

    @PUT("tasks/edit/{id}")
    Call<Task> updateTask(@Path("id") Long id, @Body Task task, @Header("Authorization") String authHeader);
    @POST("tasks/save")
    Call<Void> createTask(@Header("Authorization") String authHeader, @Body Task task);

}
