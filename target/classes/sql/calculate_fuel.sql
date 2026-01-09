WITH date_t AS (
  SELECT generate_series('2014-01-01'::date, '2024-01-01'::date, '1 year')::date as date_agg
)
select distinct r.id as reactor_id, 
	r."name" as reactor_name, 
	date_part('year', date_agg)::int as calculated_year,
	max(round(case when date_part('year', date_agg) = date_part('year', r.first_grid_connection)
			then coalesce(nullif(k.load_factor, 0)/100*3*r.termal_capacity/b.burnup, b.first_load)
		when date_part('year', date_agg) = date_part('year', r.shutdown_date)
			then 0
		else coalesce(nullif(k.load_factor, 0)/100, 0.85)*r.termal_capacity/b.burnup
	end, 5)) as fuel_per_year
from reactor r 
inner join date_t t
	on t.date_agg between r.first_grid_connection and coalesce(r.shutdown_date, date'9999-12-31')
left join kium k
	on k.reactor_id = r.id
	and k.year = date_part('year', date_agg)
left join burnup b 
	on b.reactor_type = case when r."type" = 'GCR'
								then 'MAGNOX'
							when r."type" = 'FBR'
								then 'BN'
							when r."type" = 'LWGR'
								then 'RBMK'
							else r."type" 
						end
group by r.id, r."name", date_part('year', date_agg)
order by r.id;