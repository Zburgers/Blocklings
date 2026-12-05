package com.willr27.blocklings.client.gui.control.controls.config;



/**
 * Displays and edits a float range.
 */
public class FloatRangeControl extends RangeControl<Float>
{
    /**
     * @param min           the minimum value.
     * @param max           the maximum value.
     * @param startingValue the starting value.
     */
    public FloatRangeControl(Float min, Float max, Float startingValue)
    {
        super(min, max, startingValue);
    }

    @Override
    protected Float parseValue(String text)
    {
        return Float.parseFloat(text);
    }

    @Override
    protected Float calculateValue(double percentage)
    {
        return min + (max - min) * (float) percentage;
    }
}
