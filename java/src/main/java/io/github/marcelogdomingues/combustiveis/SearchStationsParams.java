package io.github.marcelogdomingues.combustiveis;

import java.util.List;

/** Parameters for {@code DgegClient.searchStations}. Fluent setters. */
public final class SearchStationsParams {
    public List<Integer> fuelTypeIds;
    public Integer districtId;
    public List<Integer> municipalityIds;
    public int pageSize = 50;
    public int page = 1;

    public SearchStationsParams fuelTypeIds(List<Integer> v) { this.fuelTypeIds = v; return this; }
    public SearchStationsParams districtId(Integer v) { this.districtId = v; return this; }
    public SearchStationsParams municipalityIds(List<Integer> v) { this.municipalityIds = v; return this; }
    public SearchStationsParams pageSize(int v) { this.pageSize = v; return this; }
    public SearchStationsParams page(int v) { this.page = v; return this; }
}
