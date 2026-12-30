package com.iseekfree.common.sdk.mongo;

import dev.morphia.mapping.Mapper;
import dev.morphia.mapping.codec.pojo.EntityModelBuilder;
import dev.morphia.mapping.conventions.MorphiaConvention;

/**
 * Keeps MongoDB documents independent of Java implementation class names.
 *
 * <p>Atlas datastores use collection names and business fields as their
 * persistence contract. Morphia discriminator fields such as {@code _t} and
 * {@code className} are therefore disabled for every mapped entity. Legacy
 * documents that still contain those fields remain readable because the
 * decoder does not use them as a type check when discriminators are disabled.</p>
 */
public final class NoDiscriminatorMorphiaConvention implements MorphiaConvention {
    @Override
    public void apply(Mapper mapper, EntityModelBuilder builder) {
        builder.enableDiscriminator(false);
    }
}
