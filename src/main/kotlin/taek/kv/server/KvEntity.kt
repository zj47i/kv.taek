package taek.kv.server

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime

@Entity
@Table(
    name = "kv_store",
    indexes = [
        Index(name = "idx_namespace", columnList = "namespace"),
        Index(name = "idx_created_at", columnList = "created_at")]
)
data class KvEntity(
    @Id()
    @Column(name = "key", nullable = false)
    val key: String,

    @Column(name = "value", columnDefinition = "text")
    var value: String? = null,

    @Column(name = "namespace", nullable = false)
    val namespace: String,

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    val createdAt: OffsetDateTime? = null,

    @UpdateTimestamp
    @Column(name = "updated_at")
    var updatedAt: OffsetDateTime? = null
)