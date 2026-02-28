package com.project.lib.util;

import java.util.ArrayList;
import java.util.List;

public class ClassUtil {
    /**
     * 获取该Class祖宗十八代
     * @param calzz
     * @return
     */
    public static List<Class<?>> getAncestralSuperClass(Class<?> calzz){
        List<Class<?>> listSuperClass = new ArrayList<>();
        Class<?> superclass = calzz.getSuperclass();
        while (superclass != null) {
            if(superclass.getName().equals("java.lang.Object")){
                break;
            }
            listSuperClass.add(superclass);
            superclass = superclass.getSuperclass();
        }
        return listSuperClass;
    }
}
