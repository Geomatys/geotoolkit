package org.geotoolkit.filter.capability;

import java.util.Collection;
import org.geotoolkit.filter.capability.GeometryOperand;

public abstract class SpatialCapabilities {
    public abstract SpatialOperators getSpatialOperators();

    public abstract Collection<GeometryOperand> getGeometryOperands();
}
