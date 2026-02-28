package com.project.lib.net;

import com.project.lib.net.annotation.IgnorePublicParam;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import retrofit2.http.GET;
import retrofit2.http.POST;

public class RetrofitAnnotationHelper {
    public static List<String> getMatchUpUrls(List<Class<?>> apiClasses, List<Class<?>> annotationClasses) {
        List<String> result = new ArrayList<>();
        // 获取方法上的注解
        for (Class<?> clazz : apiClasses) {
            Method[] methods = clazz.getDeclaredMethods();
            for (Method method : methods) {
                for (Annotation annotation : method.getDeclaredAnnotations()) {
                    if (!annotationClasses.contains(annotation.annotationType())) {
                        continue;
                    }
                    GET get = method.getAnnotation(GET.class);
                    if(get != null){
                        result.add(get.value());
                        break;
                    }

                    POST post = method.getAnnotation(POST.class);
                    if(post != null){
                        result.add(post.value());
                        break;
                    }
                }
            }
        }
        return result;
    }
}
