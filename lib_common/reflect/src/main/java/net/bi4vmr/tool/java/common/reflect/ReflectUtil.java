package net.bi4vmr.tool.java.common.reflect;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import sun.misc.Unsafe;

/**
 * JVM 反射工具。
 *
 * @author bi4vmr@outlook.com
 * @since 1.0.0
 */
@SuppressWarnings({"unchecked"})
public class ReflectUtil {

    // Unsafe 实例，用于修改 Final 变量的值。
    private static final Unsafe UNSAFE = requireUnsafe();


    private ReflectUtil() {
        // 静态工具类，无需实例化。
    }


    /* ----- 字段相关操作 ----- */

    /**
     * 获取类的字段。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。如果方法存在访问限制，限制将被解除。
     *
     * @param clazz 目标类的 Class。
     * @param name  目标字段名称。
     * @return 目标字段。永不为空值，获取失败时抛出异常。
     * @throws NoSuchFieldException 若在当前类和父类中均未找到指定的属性，则抛出该异常。
     */
    public static Field requireField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> currentCls = clazz;

        /*
         * 遍历继承关系链，尝试查找目标字段。
         *
         * 如果一个类没有父类，说明该类已经是顶级类 Object，目标字段确实不存在，可以终止循环。
         */
        while (currentCls != null) {
            // 首先尝试查找当前类的属性
            try {
                Field field = currentCls.getDeclaredField(name);
                // 如果已获取到字段，则解除访问限制，以便后续进一步操作。
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException e) {
                // 如果当前类没有该字段，则更新当前 Class 为父类，下一轮循环在父类中继续查找。
                currentCls = currentCls.getSuperclass();
            }
        }

        // 如果循环内部并未找到字段提前返回，说明在当前类和父类中均未找到指定的字段，抛出异常。
        String error =
                "Field [" + name + "] not found in class [" + ((clazz != null) ? clazz.getName() : "NULL") +
                        "] or its superclasses.";
        throw new NoSuchFieldException(error);
    }

    /**
     * 获取类的字段。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。如果方法存在访问限制，限制将被解除。
     *
     * @param clazz 目标类的 Class。
     * @param name  目标字段名称。
     * @return 目标字段。本方法不会抛出异常，若目标属性不存在或出现其他错误则返回空值。
     */
    public static Field getField(Class<?> clazz, String name) {
        try {
            return requireField(clazz, name);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取对象的字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并读取属性值，然后转换为泛型
     * 所指定的类型并返回。
     *
     * @param <T>    字段类型。
     * @param target 目标对象实例。
     * @param name   目标字段名称。
     * @return 目标字段值。
     * @throws NoSuchFieldException   若在当前类和父类中均未找到指定的属性，则抛出该异常。
     * @throws IllegalAccessException 字段不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static <T> T requireFieldValue(Object target, String name)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = requireField(target.getClass(), name);
        // 将属性值转为目标类型并返回
        return (T) field.get(target);
    }

    /**
     * 获取对象的字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并读取属性值，然后转换为泛型
     * 所指定的类型并返回。
     * <p>
     * 本方法不会抛出异常，但属性不存在、属性存在且值为 {@code null} 两种情况都会返回空值，若需要区分二者应当使用
     * {@link #requireFieldValue(Object, String)} 方法。
     *
     * @param <T>    字段类型。
     * @param target 目标对象实例。
     * @param name   目标字段名称。
     * @return 目标字段值。
     */
    public static <T> T getFieldValue(Object target, String name) {
        try {
            return requireFieldValue(target, name);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取静态字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并读取属性值，然后转换为泛型
     * 所指定的类型并返回。
     *
     * @param <T>   字段类型。
     * @param clazz 目标类 Class。
     * @param name  目标字段名称。
     * @return 目标字段值。
     * @throws NoSuchFieldException     若在当前类和父类中均未找到指定的属性，则抛出该异常。
     * @throws IllegalArgumentException 若指定的属性不是静态成员，则抛出该异常。
     * @throws IllegalAccessException   字段不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static <T> T requireStaticValue(Class<?> clazz, String name)
            throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
        Field field = requireField(clazz, name);

        if (!Modifier.isStatic(field.getModifiers())) {
            throw new IllegalArgumentException("Field [" + name + "] is not static!");
        }

        // 将属性值转为目标类型并返回
        return (T) field.get(null);
    }

    /**
     * 获取静态字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并读取属性值，然后转换为泛型
     * 所指定的类型并返回。
     * <p>
     * 本方法不会抛出异常，但属性不存在、属性存在且值为 {@code null} 两种情况都会返回空值，若需要区分二者应当使用
     * {@link #requireStaticValue(Class, String)} 方法。
     *
     * @param <T>   字段类型。
     * @param clazz 目标类 Class。
     * @param name  目标字段名称。
     * @return 目标字段值。
     */
    public static <T> T getStaticValue(Class<?> clazz, String name) {
        try {
            return requireStaticValue(clazz, name);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 设置对象的字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并设置属性值。
     *
     * @param target 目标对象实例。
     * @param name   目标字段名称。
     * @param value  字段值。
     * @throws NoSuchFieldException   若在当前类和父类中均未找到指定的属性，则抛出该异常。
     * @throws IllegalAccessException 字段不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static void setFieldValue(Object target, String name, Object value)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = requireField(target.getClass(), name);
        field.set(target, value);
    }

    /**
     * 设置对象的字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并设置属性值。
     * <p>
     * 本方法不会抛出异常，如果目标属性不存在或出现其他错误，则放弃操作并忽略错误。
     *
     * @param target 目标对象实例。
     * @param name   目标字段名称。
     * @param value  字段值。
     * @return `true` 表示设置成功，`false` 表示设置失败。
     */
    public static boolean setFieldValueSafe(Object target, String name, Object value) {
        try {
            setFieldValue(target, name, value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 设置静态字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并设置属性值。
     *
     * @param clazz 目标类 Class。
     * @param name  目标字段名称。
     * @param value 字段值。
     * @throws NoSuchFieldException     若在当前类和父类中均未找到指定的属性，则抛出该异常。
     * @throws IllegalArgumentException 若指定的属性不是静态成员，则抛出该异常。
     * @throws IllegalAccessException   字段不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static void setStaticValue(Class<?> clazz, String name, Object value)
            throws NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
        Field field = requireField(clazz, name);

        if (!Modifier.isStatic(field.getModifiers())) {
            throw new IllegalArgumentException("Field [" + name + "] is not static!");
        }

        field.set(null, value);
    }

    /**
     * 设置静态字段值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并设置属性值。
     * <p>
     * 本方法不会抛出异常，如果目标属性不存在或出现其他错误，则放弃操作并忽略错误。
     *
     * @param clazz 目标类 Class。
     * @param name  目标字段名称。
     * @param value 字段值。
     * @return `true` 表示设置成功，`false` 表示设置失败，有异常出现。
     */
    public static boolean setStaticValueSafe(Class<?> clazz, String name, Object value) {
        try {
            setStaticValue(clazz, name, value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 设置对象的字段为空值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并将值设为 {@code null}。
     *
     * @param target 目标对象实例。
     * @param name   目标字段名称。
     * @throws NoSuchFieldException   若在当前类和父类中均未找到指定的属性，则抛出该异常。
     * @throws IllegalAccessException 字段不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static void setFieldToNull(Object target, String name) throws NoSuchFieldException, IllegalAccessException {
        setFieldValue(target, name, null);
    }

    /**
     * 设置对象的字段为空值。
     * <p>
     * 首先在当前类声明的公开和私有属性中查找，如果未找到则尝试从父类继承的属性中查找。找到属性后自动解除访问限制，并将值设为 {@code null}。
     * <p>
     * 本方法不会抛出异常，如果目标属性不存在或出现其他错误，则放弃操作并忽略错误。
     *
     * @param target 目标对象实例。
     * @param name   目标字段名称。
     * @return `true` 表示设置成功，`false` 表示设置失败，有异常出现。
     */
    public static boolean setFieldToNullSafe(Object target, String name) {
        try {
            setFieldToNull(target, name);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 设置静态 Final 字段值。
     * <p>
     * 通过 Unsafe 类修改静态 Final 字段的值，通常用于测试场景，不建议在业务场景中调用。
     * <p>
     * 该方法只能修改动态赋值的常量，对于静态赋值常量，编译器会在调用处执行内联优化，将常量值直接复制到调用处，因此修改后调用者仍会读到旧的值。
     * <p>
     * 例如：
     * <pre>{@code
     * final int x = 10;
     * setFinalStaticValue(Test.class, "x", 20);
     * System.out.println(x);  // 此时输出仍为10，因为内联优化后实际上是 "System.out.println(10)" 语句，不再关联到字段"x"。
     * }</pre>
     *
     * @param clazz 目标类 Class。
     * @param name  字段名。
     * @param value 字段值。
     * @throws NoSuchFieldException     若在当前类和父类中均未找到指定的属性，则抛出该异常。
     * @throws IllegalArgumentException 若指定的属性不是静态成员，则抛出该异常。
     */
    @SuppressWarnings("removal")
    public static void setFinalStaticValue(Class<?> clazz, String name, Object value) throws NoSuchFieldException {
        Field field = requireField(clazz, name);

        if (!Modifier.isStatic(field.getModifiers())) {
            throw new IllegalArgumentException("Field [" + name + "] is not static!");
        }

        long offset = UNSAFE.staticFieldOffset(field);
        Object base = UNSAFE.staticFieldBase(field);

        // 获取目标字段的类型
        Class<?> type = field.getType();
        // 根据字段类型调用对应的方法修改变量值
        if (type == boolean.class) {
            UNSAFE.putBoolean(base, offset, (Boolean) value);
        } else if (type == byte.class) {
            UNSAFE.putByte(base, offset, (Byte) value);
        } else if (type == char.class) {
            UNSAFE.putChar(base, offset, (Character) value);
        } else if (type == short.class) {
            UNSAFE.putShort(base, offset, (Short) value);
        } else if (type == int.class) {
            UNSAFE.putInt(base, offset, (Integer) value);
        } else if (type == long.class) {
            UNSAFE.putLong(base, offset, (Long) value);
        } else if (type == float.class) {
            UNSAFE.putFloat(base, offset, (Float) value);
        } else if (type == double.class) {
            UNSAFE.putDouble(base, offset, (Double) value);
        } else {
            UNSAFE.putObject(base, offset, value);
        }
    }

    /**
     * 设置静态 Final 字段值。
     * <p>
     * 通过 Unsafe 类修改静态 Final 字段的值，通常用于测试场景，不建议在业务场景中调用。
     * <p>
     * 本方法不会抛出异常，如果目标属性不存在或出现其他错误，则放弃操作并忽略错误。
     *
     * @param clazz 目标类 Class。
     * @param name  字段名。
     * @param value 字段值。
     * @return `true` 表示设置成功，`false` 表示设置失败。
     */
    public static boolean setFinalStaticValueSafe(Class<?> clazz, String name, Object value) {
        try {
            setFinalStaticValue(clazz, name, value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    /* ----- 方法相关操作 ----- */

    /**
     * 获取方法。
     * <p>
     * 首先在当前类声明的公开和私有方法中查找，如果未找到则尝试从父类继承的方法中查找。如果方法存在访问限制，限制将被解除。
     *
     * @param clazz          目标类 Class。
     * @param name           目标方法名称。
     * @param parameterTypes 参数类型列表。
     * @return 目标方法。
     * @throws NoSuchMethodException 若在当前类和父类中均未找到指定的方法，则抛出该异常。
     */
    public static Method requireMethod(Class<?> clazz, String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Class<?> currentCls = clazz;

        /*
         * 遍历继承关系链，尝试查找目标方法。
         *
         * 如果一个类没有父类，说明该类已经是顶级类 Object，目标方法确实不存在，可以终止循环。
         */
        while (currentCls != null) {
            try {
                Method method = currentCls.getDeclaredMethod(name, parameterTypes);
                // 如果已获取到方法，则解除访问限制，以便后续进一步操作。
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException e) {
                // 如果当前类没有该方法，则更新当前 Class 为父类，下一轮循环在父类中继续查找。
                currentCls = currentCls.getSuperclass();
            }
        }

        // 如果循环内部并未找到方法提前返回，说明在当前类和父类中均未找到指定的方法，抛出异常。
        String error =
                "Method [" + name + "] not found in class [" + ((clazz != null) ? clazz.getName() : "NULL") +
                        "] or its superclasses.";
        throw new NoSuchMethodException(error);
    }

    /**
     * 获取方法。
     * <p>
     * 首先在当前类声明的公开和私有方法中查找，如果未找到则尝试从父类继承的方法中查找。
     * <p>
     * 本方法不会抛出异常，如果目标方法不存在或出现其他错误则返回空值。
     *
     * @param clazz          目标类 Class。
     * @param name           目标方法名称。
     * @param parameterTypes 参数类型列表。
     * @return 目标方法。
     */
    public static Method getMethod(Class<?> clazz, String name, Class<?>... parameterTypes) {
        try {
            return requireMethod(clazz, name, parameterTypes);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 调用方法。
     * <p>
     * 由于单个方法只能有一个可变参数，无法实现在一个方法内既查找目标方法又调用目标方法，因此我们需要先通过
     * {@link #requireMethod(Class, String, Class[])} 或 {@link #getMethod(Class, String, Class[])} 方法获取 Method 后再使
     * 用本方法。
     *
     * @param target     目标对象，对于静态方法可传入 {@code null} 。
     * @param method     目标方法。
     * @param parameters 参数列表。
     * @throws InvocationTargetException 目标方法执行期间出现异常。
     * @throws IllegalAccessException    目标方法不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static void call(Object target, Method method, Object... parameters)
            throws InvocationTargetException, IllegalAccessException {
        // 如果这是一个静态方法，则将目标对象置为 `null` 。
        Object actualTarget = Modifier.isStatic(method.getModifiers()) ? null : target;
        method.invoke(actualTarget, parameters);
    }

    /**
     * 调用方法。
     * <p>
     * 由于单个方法只能有一个可变参数，无法实现在一个方法内既查找目标方法又调用目标方法，因此我们需要先通过
     * {@link #requireMethod(Class, String, Class[])} 或 {@link #getMethod(Class, String, Class[])} 方法获取 Method 后再使
     * 用本方法。
     * <p>
     * 本方法不会抛出异常，但如果目标方法不存在或出现其他错误则返回空值。
     *
     * @param target     目标对象，对于静态方法可传入 {@code null} 。
     * @param method     目标方法。
     * @param parameters 参数列表。
     * @return `true` 表示调用成功，`false` 表示调用失败，有异常出现。
     */
    public static boolean callSafe(Object target, Method method, Object... parameters) {
        try {
            call(target, method, parameters);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 调用方法并获取返回值。
     * <p>
     * 由于单个方法只能有一个可变参数，无法实现在一个方法内既查找目标方法又调用目标方法，因此我们需要先通过
     * {@link #requireMethod(Class, String, Class[])} 或 {@link #getMethod(Class, String, Class[])} 方法获取Method后再使用
     * 本方法。
     * <p>
     * 本方法会将目标方法的返回值转换为泛型所指定的类型并返回，如果目标方法返回空值则本方法也返回空值。
     *
     * @param <T>        返回值类型。
     * @param target     目标对象，对于静态方法可传入 {@code null}。
     * @param method     目标方法。
     * @param parameters 参数列表。
     * @return 目标方法的返回值，将被转为泛型所指定的类型。
     * @throws InvocationTargetException 目标方法执行期间出现异常。
     * @throws IllegalAccessException    目标方法不可访问，由于本方法已经解除了访问限制，通常不会出现该异常。
     */
    public static <T> T callFor(Object target, Method method, Object... parameters)
            throws InvocationTargetException, IllegalAccessException {
        // 如果这是一个静态方法，则将目标对象置为 `null`。
        Object actualTarget = Modifier.isStatic(method.getModifiers()) ? null : target;
        Object result = method.invoke(actualTarget, parameters);
        return (T) result;
    }

    /**
     * 调用方法并获取返回值。
     * <p>
     * 由于单个方法只能有一个可变参数，无法实现在一个方法内既查找目标方法又调用目标方法，因此我们需要先通过
     * {@link #requireMethod(Class, String, Class[])} 或 {@link #getMethod(Class, String, Class[])} 方法获取 Method 后再使
     * 用本方法。
     * <p>
     * 本方法会将目标方法的返回值转换为泛型所指定的类型并返回，如果目标方法返回空值则本方法也返回空值。
     * <p>
     * 本方法不会抛出异常，但如果目标方法不存在或出现其他错误则返回空值。
     *
     * @param <T>        返回值类型。
     * @param target     目标对象，对于静态方法可传入 {@code null}。
     * @param method     目标方法。
     * @param parameters 参数列表。
     * @return 目标方法的返回值，将被转为泛型所指定的类型。
     */
    public static <T> T callForSafe(Object target, Method method, Object... parameters) {
        try {
            return callFor(target, method, parameters);
        } catch (Exception e) {
            return null;
        }
    }


    /* ----- 构造方法相关操作 ----- */

    /**
     * 获取构造方法。
     * <p>
     * 如果构造方法存在访问限制，限制将被解除。
     *
     * @param <T>            目标类型。
     * @param clazz          目标类 Class。
     * @param parameterTypes 参数类型列表。
     * @return 目标构造方法。
     * @throws NoSuchMethodException 若未找到指定的构造方法，则抛出该异常。
     */
    public static <T> Constructor<T> requireConstructor(Class<T> clazz, Class<?>... parameterTypes) throws NoSuchMethodException {
        Constructor<T> constructor = clazz.getDeclaredConstructor(parameterTypes);
        // 解除访问限制，以便后续进一步操作。
        constructor.setAccessible(true);
        return constructor;
    }

    /**
     * 获取构造方法。
     * <p>
     * 本方法不会抛出异常，但如果目标构造方法不存在或出现其他错误则返回空值。
     *
     * @param <T>            目标类型。
     * @param clazz          目标类 Class。
     * @param parameterTypes 参数类型列表。
     * @return 目标构造方法。
     */
    public static <T> Constructor<T> getConstructor(Class<T> clazz, Class<?>... parameterTypes) {
        try {
            return requireConstructor(clazz, parameterTypes);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 通过指定的构造方法创建实例。
     * <p>
     * 由于单个方法只能有一个可变参数，无法实现在一个方法内既查找目标构造方法又调用它，因此我们需要先通过
     * {@link #requireConstructor(Class, Class[])} 或 {@link #getConstructor(Class, Class[])} 方法获取 Constructor 后再
     * 使用本方法。
     *
     * @param <T>         目标类型。
     * @param constructor 目标构造方法。
     * @param parameters  参数列表。
     * @return 新的实例。
     * @throws InstantiationException    若目标类是抽象类或接口，则抛出该异常。
     * @throws InvocationTargetException 构造方法执行期间出现异常。
     * @throws IllegalAccessException    构造方法不可访问，由于获取构造方法时已经解除了访问限制，通常不会出现该异常。
     */
    public static <T> T newInstance(Constructor<T> constructor, Object... parameters)
            throws InstantiationException, InvocationTargetException, IllegalAccessException {
        return constructor.newInstance(parameters);
    }

    /**
     * 通过指定的构造方法创建实例。
     * <p>
     * 由于单个方法只能有一个可变参数，无法实现在一个方法内既查找目标构造方法又调用它，因此我们需要先通过
     * {@link #requireConstructor(Class, Class[])} 或 {@link #getConstructor(Class, Class[])} 方法获取 Constructor 后再
     * 使用本方法。
     * <p>
     * 本方法不会抛出异常，但如果出现错误则返回空值。
     *
     * @param <T>         目标类型。
     * @param constructor 目标构造方法。
     * @param parameters  参数列表。
     * @return 新的实例。
     */
    public static <T> T newInstanceSafe(Constructor<T> constructor, Object... parameters) {
        try {
            return newInstance(constructor, parameters);
        } catch (Exception e) {
            return null;
        }
    }


    /* ----- 内部方法 ----- */

    /**
     * 获取 Unsafe 实例。
     *
     * @return Unsafe 实例。
     */
    private static Unsafe requireUnsafe() {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe) field.get(null);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to get UNSAFE instance!", e);
        }
    }
}
