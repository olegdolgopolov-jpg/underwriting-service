group = "com.huspy.template.core"

dependencies {
    api(libs.springBeans)
    api(libs.springContext)
    api(libs.springDataCommons)
    api(libs.springTx)
    api(libs.springBootStarterJson)
    api(libs.jacksonModuleKotlin)
    api(libs.huspyCommons)

    testFixturesApi(libs.datafaker)
    testFixturesApi(libs.springBootStarterTest) {
        exclude(module = "mockito-core")
    }
    testFixturesApi(libs.mockk)
    testFixturesApi(libs.assertj)
    testFixturesApi(libs.springMockk)
}
