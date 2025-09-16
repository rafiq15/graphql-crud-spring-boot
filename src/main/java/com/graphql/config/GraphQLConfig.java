package com.graphql.config;

import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.GraphQLScalarType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Configuration
public class GraphQLConfig {

    private final ApplicationProperties appProperties;
    private static final DateTimeFormatter INPUT_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public GraphQLConfig(ApplicationProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Bean
    public RuntimeWiringConfigurer runtimeWiringConfigurer() {
        return wiringBuilder -> wiringBuilder
                .scalar(customDateTimeScalar());
    }

    private GraphQLScalarType customDateTimeScalar() {
        return GraphQLScalarType.newScalar()
                .name("DateTime")
                .description("A custom scalar for formatted date time")
                .coercing(new Coercing<OffsetDateTime, String>() {
                    @Override
                    public String serialize(Object dataFetcherResult) throws CoercingSerializeException {
                        if (dataFetcherResult instanceof OffsetDateTime) {
                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(appProperties.getDateFormat());
                            return ((OffsetDateTime) dataFetcherResult).atZoneSameInstant(ZoneId.of(appProperties.getTimezone()))
                                    .format(formatter);
                        }
                        throw new CoercingSerializeException("Unable to serialize " + dataFetcherResult + " as a DateTime");
                    }

                    @Override
                    public OffsetDateTime parseValue(Object input) throws CoercingParseValueException {
                        if (input instanceof String) {
                            try {
                                return OffsetDateTime.parse((String) input, INPUT_FORMATTER);
                            } catch (Exception e) {
                                DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern(appProperties.getDateFormat());
                                return OffsetDateTime.parse((String) input, customFormatter);
                            }
                        }
                        throw new CoercingParseValueException("Unable to parse variable value " + input + " as a DateTime");
                    }

                    @Override
                    public OffsetDateTime parseLiteral(Object input) throws CoercingParseLiteralException {
                        if (input instanceof String) {
                            try {
                                return OffsetDateTime.parse((String) input, INPUT_FORMATTER);
                            } catch (Exception e) {
                                DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern(appProperties.getDateFormat());
                                return OffsetDateTime.parse((String) input, customFormatter);
                            }
                        }
                        throw new CoercingParseLiteralException("Unable to parse literal " + input + " as a DateTime");
                    }
                })
                .build();
    }
}
