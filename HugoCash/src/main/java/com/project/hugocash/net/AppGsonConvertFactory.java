package com.project.hugocash.net;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.GsonUtils;
import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonWriter;
import com.project.hugocash.app.Application;
import com.project.hugocash.bean.ApiResponse;
import com.project.hugocash.app.Application;
import com.project.lib.net.exception.ServerException;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import okio.Buffer;
import retrofit2.Converter;
import retrofit2.Retrofit;

public class AppGsonConvertFactory extends Converter.Factory {

    private final Gson gson;

    public static AppGsonConvertFactory create() {
        return create(GsonUtils.getGson());
    }

    public static AppGsonConvertFactory create(Gson gson) {
        if (gson == null) throw new NullPointerException("gson == null");
        return new AppGsonConvertFactory(gson);
    }

    private AppGsonConvertFactory(Gson gson) {
        this.gson = gson;
    }

    @Override
    public Converter<?, RequestBody> requestBodyConverter(@NonNull Type type,
                                                          @NonNull Annotation[] parameterAnnotations,
                                                          @NonNull Annotation[] methodAnnotations,
                                                          @NonNull Retrofit retrofit) {
        TypeAdapter<?> adapter = gson.getAdapter(TypeToken.get(type));
        return new GsonRequestBodyConverter<>(gson, adapter);
    }

    @Override
    public Converter<ResponseBody, ?> responseBodyConverter(@NonNull Type type, @NonNull Annotation[] annotations, @NonNull Retrofit retrofit) {
        return new AppResponseBodyConverter(gson, TypeToken.get(type));
    }

    final static class AppResponseBodyConverter implements Converter<ResponseBody, Object> {
        private final TypeAdapter<?> adapter;
        private final TypeToken<?> typeToken;

        public AppResponseBodyConverter(Gson gson, TypeToken<?> typeToken) {
            this.typeToken = typeToken;
            adapter = gson.getAdapter(typeToken);
        }


        @Override
        public Object convert(@NonNull ResponseBody value) throws IOException {
            try {
                String bodyStr = value.string();
                JSONObject bodyJSON = new JSONObject(bodyStr);
                int code = bodyJSON.getInt("status");
                if (code == 200) {
                    Class<?> targetClass = typeToken.getRawType();
                    if (targetClass == String.class) {
                        return bodyStr;
                    } else if (targetClass == ApiResponse.class) {
                        return adapter.fromJson(bodyStr);
                    } else if (targetClass == JSONObject.class) {
                        return bodyJSON.isNull("data") ? new JSONObject() : bodyJSON.optJSONObject("data");
                    } else if (targetClass == List.class) {
                        String dataStr = bodyJSON.getString("data");
                        return adapter.fromJson(dataStr.isEmpty() ? "[]" : dataStr);
                    }
                    return bodyJSON.has("data") ? adapter.fromJson(bodyJSON.optString("data")) : bodyJSON;
                } else if (code == 403) {
                    Application.getInstance().logout();
                } else {
                    throw new ServerException(code, bodyJSON.optString("message"));
                }

            } catch (JSONException e) {
                e.printStackTrace();
            } finally {
                value.close();
            }
            return null;
        }
    }

    final static class GsonRequestBodyConverter<T> implements Converter<T, RequestBody> {
        private static final MediaType MEDIA_TYPE = MediaType.get("application/json; charset=UTF-8");

        private final Gson gson;
        private final TypeAdapter<T> adapter;

        GsonRequestBodyConverter(Gson gson, TypeAdapter<T> adapter) {
            this.gson = gson;
            this.adapter = adapter;
        }

        @Override
        public RequestBody convert(@NotNull T value) throws IOException {
            Buffer buffer = new Buffer();
            Writer writer = new OutputStreamWriter(buffer.outputStream(), StandardCharsets.UTF_8);
            JsonWriter jsonWriter = gson.newJsonWriter(writer);
            adapter.write(jsonWriter, value);
            jsonWriter.close();
            return RequestBody.create(MEDIA_TYPE, buffer.readByteString());
        }
    }
}
