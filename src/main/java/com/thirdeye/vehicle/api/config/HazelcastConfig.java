package com.thirdeye.vehicle.api.config;

import com.hazelcast.config.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class HazelcastConfig {

	@Value("${hazelcast.aws-enabled:false}")
	boolean awsEnabled;

	@Bean
	@Primary
	public Config hazelcastConfiguration() {
		Config cfg = Config.load();
		cfg.getNetworkConfig().getJoin().getAwsConfig().setEnabled(awsEnabled);
		cfg.getNetworkConfig().getJoin().getMulticastConfig().setEnabled(!awsEnabled);
		return cfg;
	}

}
