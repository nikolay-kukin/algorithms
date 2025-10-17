CREATE SCHEMA IF NOT EXISTS catalog;

CREATE TABLE catalog.entity (
                                cid UUID PRIMARY KEY,
                                pcid UUID REFERENCES catalog.entity(cid) ON DELETE CASCADE,
                                slug TEXT NOT NULL,
                                logo TEXT,
                                active BOOLEAN DEFAULT TRUE
);

CREATE TABLE catalog.translation (
                                     cid UUID REFERENCES catalog.entity(cid) ON DELETE CASCADE,
                                     locale TEXT NOT NULL,
                                     name TEXT NOT NULL
);

CREATE OR REPLACE VIEW catalog.catalog_url_ru AS
WITH RECURSIVE cte_tree AS (
    SELECT
        node.cid,
        node.pcid,
        node.slug,
        node.logo,
        node.active,
        t.name,
        0 AS level,
        ARRAY[]::text[]  AS cpath_name,
        ARRAY[t.name]    AS fpath_name,
        ARRAY[]::text[]  AS cpath_slug,
        ARRAY[node.slug] AS fpath_slug
    FROM catalog.entity node
             LEFT JOIN catalog.translation t
                       ON t.cid = node.cid
                           AND t.locale = 'ru'::text
    WHERE node.pcid IS NULL

    UNION ALL

    SELECT
        n.cid,
        n.pcid,
        n.slug,
        n.logo,
        n.active,
        tr.name,
        parent.level + 1 AS level,
        parent.fpath_name AS cpath_name,
        parent.fpath_name || tr.name AS fpath_name,
        parent.fpath_slug AS cpath_slug,
        parent.fpath_slug || n.slug AS fpath_slug
    FROM catalog.entity n
             JOIN cte_tree parent ON n.pcid = parent.cid
             LEFT JOIN catalog.translation tr
                       ON tr.cid = n.cid
                           AND tr.locale = 'ru'::text
    WHERE n.active = true
)
SELECT
    cte_tree.cid,
    cte_tree.pcid,
    cte_tree.logo,
    cte_tree.active,
    cte_tree.level,
    to_jsonb(cte_tree.cpath_name) AS cpath_name,
    to_jsonb(cte_tree.fpath_name) AS fpath_name,
    to_jsonb(cte_tree.cpath_slug) AS cpath_slug,
    to_jsonb(cte_tree.fpath_slug) AS fpath_slug
FROM cte_tree;
