using System.Globalization;
using System.Text.RegularExpressions;

namespace PrecosCombustiveis;

/// <summary>Helpers for DGEG price strings and common fuel-type ids.</summary>
public static partial class Prices
{
    public const int Gasolina95 = 3201;
    public const int Gasolina95Especial = 3205;
    public const int Gasolina98 = 3400;
    public const int GasoleoSimples = 2101;
    public const int GasoleoEspecial = 2105;
    public const int GasoleoColorido = 2150;

    [GeneratedRegex(@"(\d+),(\d+)")]
    private static partial Regex PriceRegex();

    /// <summary>
    /// Parse a DGEG localized price string into a double.
    /// <c>Prices.Parse("1,889 €")</c> → 1.889. Returns <see cref="double.NaN"/> if unparseable.
    /// </summary>
    public static double Parse(string? price)
    {
        if (string.IsNullOrEmpty(price)) return double.NaN;
        var m = PriceRegex().Match(price.Replace(" ", ""));
        if (m.Success)
        {
            return double.Parse($"{m.Groups[1].Value}.{m.Groups[2].Value}", CultureInfo.InvariantCulture);
        }
        return double.TryParse(price.Replace(",", "."), NumberStyles.Any, CultureInfo.InvariantCulture, out var v)
            ? v : double.NaN;
    }
}
