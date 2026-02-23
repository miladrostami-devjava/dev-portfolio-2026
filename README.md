## Redis Caching Implementation

Redis is integrated into the backend to provide high-performance caching for frequently accessed data. This significantly reduces database load, improves API response time, and enhances overall system scalability.

### Key Features

- **Cache Type**: Redis (in-memory key-value store)
- **Cache Manager**: `RedisCacheManager` with JSON serialization (Jackson)
- **TTL (Time To Live)**: 10 minutes (configurable via `spring.cache.redis.time-to-live=600000`)
- **Null values**: Not cached (`disableCachingNullValues=true`)
- **Serialization**: Jackson2JsonRedisSerializer for complex DTOs and entities
- **Eviction Strategy**: Cache invalidation on write operations (`@CacheEvict`)

### Cached Methods (ProjectService)

The following public read operations are cached:

| Method                        | Cache Key                          | Cache Scope       | Purpose                              |
|-------------------------------|------------------------------------|-------------------|--------------------------------------|
| `getAllProjects()`            | `projects::all`                    | Entire list       | Homepage / Projects list             |
| `getProjectBySlug(slug)`      | `projects::slug:{slug}`            | Per project       | Project detail page                  |
| `getFeaturedProjects()`       | `projects::featured`               | Featured items    | Featured section                     |
| `getTopViewedProjects(limit)` | `projects::top-viewed:{limit}`     | Top viewed        | Popular projects widget              |
| `getProjectsByTag(tag)`       | `projects::tag:{tag}`              | Per tag           | Tag-based filtering                  |
| `searchProjects(keyword)`     | `projects::search:{keyword}`       | Search results    | Search functionality                 |
| `getProjectsPaginated(...)`   | `projects::paginated:page:{n}:size:{m}` | Paginated pages | Infinite scroll / list pagination    |

### Cache Invalidation (Eviction)

Write operations automatically clear or update cache:

| Operation          | Annotation                  | Effect                              |
|--------------------|-----------------------------|-------------------------------------|
| Create project     | `@CacheEvict(allEntries=true)` | Clears **all** project-related cache |
| Update project     | `@CacheEvict(allEntries=true)` + `@CachePut` | Clears all + updates single item cache |
| Delete project     | `@CacheEvict(allEntries=true)` | Clears all project cache             |
| Increment view     | `@CacheEvict(allEntries=true)` | Clears all (view count changed)      |

### Configuration (RedisConfig.java)

```java
@Configuration
@EnableCaching
public class RedisConfig {
    // Lettuce connection factory
    // Jackson2JsonRedisSerializer with proper ObjectMapper typing
    // TTL configurable via properties
    // Null values disabled
}