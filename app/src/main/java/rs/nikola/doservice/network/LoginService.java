

package rs.nikola.doservice.network;

import retrofit2.Call;
import retrofit2.http.Header;
import retrofit2.http.POST;
import rs.nikola.doservice.model.LoginResponse;

public interface LoginService {
    @POST("login")
    Call<LoginResponse> login(@Header("Authorization") String authHeader);
}