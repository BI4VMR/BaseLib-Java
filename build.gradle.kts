// Gradle 插件声明
plugins {
    alias(privateLibJava.plugins.repo.private).apply(false)
    alias(privateLibJava.plugins.repo.public).apply(false)
    alias(privateLibJava.plugins.publish.private).apply(false)
}


val pluginMavenRepoPrivate: String = privateLibJava.plugins.repo.private.get().pluginId
val pluginMavenRepoPublic: String = privateLibJava.plugins.repo.public.get().pluginId

// 为子工程应用自定义插件
subprojects {
    project.pluginManager.apply(pluginMavenRepoPrivate)
    project.pluginManager.apply(pluginMavenRepoPublic)

    tasks.withType<JavaCompile>().configureEach {
        // 屏蔽使用高版本 JDK 编译 Java 8 字节码时的警告信息。
        options.compilerArgs.add("-Xlint:-options")
    }
}
