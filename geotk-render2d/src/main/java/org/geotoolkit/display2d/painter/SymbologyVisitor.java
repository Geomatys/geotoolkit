/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2024, Geomatys
 *
 *    This library is free software; you can redistribute it and/or
 *    modify it under the terms of the GNU Lesser General Public
 *    License as published by the Free Software Foundation;
 *    version 2.1 of the License.
 *
 *    This library is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *    Lesser General Public License for more details.
 */
package org.geotoolkit.display2d.painter;

import org.opengis.filter.LogicalOperator;
import org.opengis.filter.Filter;
import org.opengis.filter.Expression;
import org.opengis.filter.Literal;
import org.opengis.filter.ValueReference;
import org.geotoolkit.style.AnchorPoint;
import org.geotoolkit.style.ChannelSelection;
import org.geotoolkit.style.ColorMap;
import org.geotoolkit.style.ColorReplacement;
import org.geotoolkit.style.ContrastEnhancement;
import org.geotoolkit.style.Description;
import org.geotoolkit.style.Displacement;
import org.geotoolkit.style.ExtensionSymbolizer;
import org.geotoolkit.style.ExternalGraphic;
import org.geotoolkit.style.ExternalMark;
import org.geotoolkit.style.FeatureTypeStyle;
import org.geotoolkit.style.Fill;
import org.geotoolkit.style.Font;
import org.geotoolkit.style.Graphic;
import org.geotoolkit.style.GraphicFill;
import org.geotoolkit.style.GraphicLegend;
import org.geotoolkit.style.GraphicStroke;
import org.geotoolkit.style.GraphicalSymbol;
import org.geotoolkit.style.Halo;
import org.geotoolkit.style.LabelPlacement;
import org.geotoolkit.style.LinePlacement;
import org.geotoolkit.style.LineSymbolizer;
import org.geotoolkit.style.Mark;
import org.geotoolkit.style.PointPlacement;
import org.geotoolkit.style.PointSymbolizer;
import org.geotoolkit.style.PolygonSymbolizer;
import org.geotoolkit.style.RasterSymbolizer;
import org.geotoolkit.style.Rule;
import org.geotoolkit.style.SelectedChannelType;
import org.geotoolkit.style.ShadedRelief;
import org.geotoolkit.style.Stroke;
import org.geotoolkit.style.Style;
import org.geotoolkit.style.Symbolizer;
import org.geotoolkit.style.TextSymbolizer;

import static org.apache.sis.util.collection.Containers.nonNull;


/**
 * Loops on all objects contained in a style.
 * Sub classes are expected to override interested methods to fill their objectives.
 *
 * <p>
 * NOTE: this class is a first draft subject to modifications.
 * </p>
 *
 * @author  Johann Sorel (Geomatys)
 * @version 1.2
 * @since   1.2
 */
public abstract class SymbologyVisitor {
    protected SymbologyVisitor() {
    }

    protected void visit(final Style candidate) {
        if (candidate != null) {
            nonNull(candidate.featureTypeStyles()).forEach(this::visit);
        }
    }

    protected void visit(final FeatureTypeStyle candidate) {
        if (candidate != null) {
            nonNull(candidate.rules()).forEach(this::visit);
        }
    }

    protected void visit(final Rule candidate) {
        if (candidate != null) {
            nonNull(candidate.symbolizers()).forEach(this::visit);
        }
    }

    protected void visit(final Symbolizer candidate) {
        if (candidate instanceof PointSymbolizer) {
            visit((PointSymbolizer) candidate);
        } else if (candidate instanceof LineSymbolizer) {
            visit((LineSymbolizer) candidate);
        } else if (candidate instanceof PolygonSymbolizer) {
            visit((PolygonSymbolizer) candidate);
        } else if (candidate instanceof TextSymbolizer) {
            visit((TextSymbolizer) candidate);
        } else if (candidate instanceof RasterSymbolizer) {
            visit((RasterSymbolizer) candidate);
        } else if (candidate instanceof ExtensionSymbolizer) {
            visit((ExtensionSymbolizer) candidate);
        } else if (candidate != null) {
            throw new IllegalArgumentException("Unexpected symbolizer " + candidate);
        }
    }

    protected void visit(final PointSymbolizer candidate) {
        if (candidate != null) {
            visit(candidate.getGeometry());
            visit(candidate.getGraphic());
        }
    }

    protected void visit(final LineSymbolizer candidate) {
        if (candidate != null) {
            visit(candidate.getGeometry());
            visit(candidate.getPerpendicularOffset());
            visit(candidate.getStroke());
        }
    }

    protected void visit(final PolygonSymbolizer candidate) {
        if (candidate != null) {
            visit(candidate.getGeometry());
            visit(candidate.getPerpendicularOffset());
            visit(candidate.getDisplacement());
            visit(candidate.getFill());
            visit(candidate.getStroke());
        }
    }

    protected void visit(final TextSymbolizer candidate) {
        if (candidate != null) {
            visit(candidate.getGeometry());
            visit(candidate.getLabel());
            visit(candidate.getFill());
            visit(candidate.getFont());
            visit(candidate.getHalo());
            visit(candidate.getLabelPlacement());
        }
    }

    protected void visit(final RasterSymbolizer candidate) {
        if (candidate != null) {
            visit(candidate.getGeometry());
            visit(candidate.getOpacity());
            visit(candidate.getChannelSelection());
            visit(candidate.getColorMap());
            visit(candidate.getContrastEnhancement());
            visit(candidate.getImageOutline());
            visit(candidate.getShadedRelief());
        }
    }

    protected void visit(final ExtensionSymbolizer candidate) {
        if (candidate != null) {
            visit(candidate.getGeometry());
            candidate.getParameters().values().forEach(this::visit);
        }
    }

    protected void visit(final Graphic candidate) {
        if (candidate != null) {
            visit(candidate.getOpacity());
            visit(candidate.getRotation());
            visit(candidate.getSize());
            visit(candidate.getAnchorPoint());
            visit(candidate.getDisplacement());
            nonNull(candidate.graphicalSymbols()).forEach(this::visit);
        }
    }

    protected void visit(final GraphicalSymbol candidate) {
        if (candidate instanceof Mark) {
            visit((Mark) candidate);
        } else if (candidate instanceof ExternalGraphic) {
            visit((ExternalGraphic) candidate);
        } else if (candidate != null) {
            throw new IllegalArgumentException("Unexpected GraphicalSymbol " + candidate);
        }
    }

    protected void visit(final Mark candidate) {
        if (candidate != null) {
            visit(candidate.getExternalMark());
            visit(candidate.getFill());
            visit(candidate.getStroke());
            visit(candidate.getWellKnownName());
        }
    }

    protected void visit(final ExternalGraphic candidate) {
        nonNull(candidate.getColorReplacements()).forEach(this::visit);
    }

    protected void visit(final ExternalMark candidate) {
    }

    protected void visit(final Stroke candidate) {
        if (candidate != null) {
            visit(candidate.getColor());
            visit(candidate.getDashOffset());
            visit(candidate.getGraphicFill());
            visit(candidate.getGraphicStroke());
            visit(candidate.getLineCap());
            visit(candidate.getLineJoin());
            visit(candidate.getOpacity());
            visit(candidate.getWidth());
        }
    }

    protected void visit(final Description candidate) {
    }

    protected void visit(final Displacement candidate) {
        if (candidate != null) {
            visit(candidate.getDisplacementX());
            visit(candidate.getDisplacementY());
        }
    }

    protected void visit(final Fill candidate) {
        if (candidate != null) {
            visit(candidate.getGraphicFill());
            visit(candidate.getColor());
            visit(candidate.getOpacity());
        }
    }

    protected void visit(final Font candidate) {
        if (candidate != null) {
            candidate.getFamily().forEach(this::visit);
            visit(candidate.getSize());
            visit(candidate.getStyle());
            visit(candidate.getWeight());
        }
    }

    protected void visit(final GraphicFill candidate) {
        visit((Graphic) candidate);
    }

    protected void visit(final GraphicStroke candidate) {
        if (candidate != null) {
            visit((Graphic) candidate);
            visit(candidate.getGap());
            visit(candidate.getInitialGap());
        }
    }

    protected void visit(final LabelPlacement candidate) {
        if (candidate instanceof PointPlacement) {
            visit((PointPlacement) candidate);
        } else if (candidate instanceof LinePlacement) {
            visit((LinePlacement) candidate);
        } else if (candidate != null) {
            throw new IllegalArgumentException("Unexpected Placement " + candidate);
        }
    }

    protected void visit(final PointPlacement candidate) {
        if (candidate != null) {
            visit(candidate.getAnchorPoint());
            visit(candidate.getDisplacement());
            visit(candidate.getRotation());
        }
    }

    protected void visit(final AnchorPoint candidate) {
        if (candidate != null) {
            visit(candidate.getAnchorPointX());
            visit(candidate.getAnchorPointY());
        }
    }

    protected void visit(final LinePlacement candidate) {
        if (candidate != null) {
            visit(candidate.getGap());
            visit(candidate.getInitialGap());
            visit(candidate.getPerpendicularOffset());
        }
    }

    protected void visit(final GraphicLegend candidate) {
        visit((Graphic) candidate);
    }

    protected void visit(final Halo candidate) {
        if (candidate != null) {
            visit(candidate.getFill());
            visit(candidate.getRadius());
        }
    }

    protected void visit(final ColorMap candidate) {
        if (candidate != null) {
            visit(candidate.getFunction());
        }
    }

    protected void visit(final ColorReplacement candidate) {
        if (candidate != null) {
            visit(candidate.getRecoding());
        }
    }

    protected void visit(final ContrastEnhancement candidate) {
        if (candidate != null) {
            visit(candidate.getGammaValue());
        }
    }

    protected void visit(final ChannelSelection candidate) {
        if (candidate != null) {
            visit(candidate.getGrayChannel());
            final SelectedChannelType[] rgbChannels = candidate.getRGBChannels();
            if (rgbChannels != null) {
                for (final SelectedChannelType sct : rgbChannels) {
                    visit(sct);
                }
            }
        }
    }

    protected void visit(final SelectedChannelType candidate) {
        if (candidate != null) {
            visit(candidate.getContrastEnhancement());
        }
    }

    protected void visit(final ShadedRelief candidate) {
        if (candidate != null) {
            visit(candidate.getReliefFactor());
        }
    }

    /**
     * Find all value references and literal in the given expression and its parameters.
     * This method invokes itself recursively.
     *
     * @param  candidate  the filter to examine, or {@code null} if none.
     */
    protected void visit(final Filter<?> candidate) {
        if (candidate != null) {
            if (candidate instanceof LogicalOperator<?>) {
                ((LogicalOperator<?>) candidate).getOperands().forEach(this::visit);
            } else {
                candidate.getExpressions().forEach(this::visit);
            }
        }
    }

    /**
     * Find all value references and literal in the given expression and its parameters.
     * This method invokes itself recursively.
     *
     * @param  candidate  the expression to examine, or {@code null} if none.
     */
    protected void visit(final Expression<?,?> candidate) {
        if (candidate != null) {
            if (candidate instanceof ValueReference<?,?>) {
                visitProperty((ValueReference<?,?>) candidate);
            } else if (candidate instanceof Literal<?,?>) {
                visitLiteral((Literal<?,?>) candidate);
            } else {
                candidate.getParameters().forEach(this::visit);
            }
        }
    }

    /**
     * Invoked by {@link #visit(Expression)} for each value reference.
     *
     * @param  expression  a value reference found in a chain of expressions.
     */
    protected void visitProperty(ValueReference<?,?> expression) {
    }

    /**
     * Invoked by {@link #visit(Expression)} for each literal.
     *
     * @param  expression  a literal found in a chain of expressions.
     */
    protected void visitLiteral(Literal<?,?> expression) {
    }
}
