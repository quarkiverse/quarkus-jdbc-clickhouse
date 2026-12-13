package io.quarkiverse.jdbc.clickhouse.deployment;

import com.clickhouse.jdbc.DataSourceImpl;
import com.clickhouse.jdbc.Driver;

import io.quarkiverse.jdbc.clickhouse.runtime.ClickHouseAgroalConnectionConfigurer;
import io.quarkus.agroal.spi.JdbcDriverBuildItem;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.processor.BuiltinScope;
import io.quarkus.datasource.deployment.spi.DefaultDataSourceDbKindBuildItem;
import io.quarkus.deployment.Capabilities;
import io.quarkus.deployment.Capability;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.SslNativeConfigBuildItem;
import io.quarkus.deployment.builditem.nativeimage.RuntimeInitializedPackageBuildItem;
import io.quarkus.devservices.datasource.common.DevServicesDatasourceConfigurationHandlerBuildItem;
import io.quarkus.deployment.builditem.nativeimage.NativeImageResourcePatternsBuildItem;

@SuppressWarnings("unused")
class JdbcClickhouseProcessor {

    private static final String FEATURE = "jdbc-clickhouse";

    static final String DB_KIND = "clickhouse";
    static final String DRIVER_NAME = Driver.class.getName();
    static final String DATA_SOURCE_NAME = DataSourceImpl.class.getName();

    @BuildStep
    FeatureBuildItem feature() {
        return new FeatureBuildItem(FEATURE);
    }

    @BuildStep
    void registerDriver(BuildProducer<JdbcDriverBuildItem> jdbcDriver,
            SslNativeConfigBuildItem sslNativeConfigBuildItem) {

        jdbcDriver.produce(
                new JdbcDriverBuildItem(
                        DB_KIND,
                        DRIVER_NAME,
                        DATA_SOURCE_NAME));
    }

    @BuildStep
    DevServicesDatasourceConfigurationHandlerBuildItem devDbHandler() {
        return DevServicesDatasourceConfigurationHandlerBuildItem.jdbc(DB_KIND);
    }

    @BuildStep
    void configureAgroalConnection(BuildProducer<AdditionalBeanBuildItem> additionalBeans,
            Capabilities capabilities) {
        if (capabilities.isPresent(Capability.AGROAL)) {
            additionalBeans
                    .produce(new AdditionalBeanBuildItem.Builder().addBeanClass(ClickHouseAgroalConnectionConfigurer.class)
                            .setDefaultScope(BuiltinScope.APPLICATION.getName())
                            .setUnremovable()
                            .build());
        }
    }

    @BuildStep
    void registerDefaultDbType(BuildProducer<DefaultDataSourceDbKindBuildItem> dbKind) {
        dbKind.produce(new DefaultDataSourceDbKindBuildItem(DB_KIND));
    }

    @BuildStep
    RuntimeInitializedPackageBuildItem initializeZstdAtRuntime() {
        return new RuntimeInitializedPackageBuildItem("com.github.luben.zstd");
    }

    @BuildStep
    NativeImageResourcePatternsBuildItem includeZstdNativeLibraries() {
        return NativeImageResourcePatternsBuildItem.builder()
                .includeGlobs(
                        "**/libzstd-jni-*.so",
                        "**/libzstd-jni-*.dylib",
                        "**/libzstd-jni-*.dll")
                .build();
    }
}
