pluginManagement {
    repositories {
        maven {
            url =uri("https://maven.myket.ir")
        }
        // آیینه برای پلاگین‌های گرادل
        maven { url =uri("https://mirrors.aliyun.com/gradle-plugin/") }
        // مون مرکزی آیینه شده
        maven { url =uri("https://mirrors.aliyun.com/maven-central/") }
        // مخزن گوگل آیینه شده (برای پلاگین‌های اختصاصی اندروید)
        maven { url =uri("https://mirrors.aliyun.com/google/") }
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven {
            url =uri("https://maven.myket.ir")
        }
        // همین آیینه‌ها را برای وابستگی‌های کتابخانه‌ای تعریف کنید
        maven { url =uri("https://mirrors.aliyun.com/maven-central/") }
        maven { url =uri("https://mirrors.aliyun.com/google/") }
        // در صورت نیاز
        maven { url =uri("https://mirrors.aliyun.com/jcenter/") }
        // همچنین میتوانید از آیینه دانشگاه چینهوا استفاده کنید:
         maven { url =uri("https://mirrors.tuna.tsinghua.edu.cn/gradle/") }
        google()
        mavenCentral()
    }
}

rootProject.name = "SadeAccounting"
include(":app")
