package rs.nikola.doservice.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import rs.nikola.doservice.model.LookupItem;
import rs.nikola.doservice.model.LookupsResponse;

public interface LookupService {

    @GET("lookups/statuses")
    Call<List<LookupItem>> getTaskStatuses(@Header("Authorization") String authHeader);

    @GET("lookups/service-types")
    Call<List<LookupItem>> getServiceTypes(@Header("Authorization") String authHeader);

    @GET("lookups/task-types")
    Call<LookupsResponse> getLookupForTask(@Header("Authorization") String authHeader);
}
