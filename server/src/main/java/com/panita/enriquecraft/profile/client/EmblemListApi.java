package com.panita.enriquecraft.profile.client;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * The part of the Panita API that answers about emblems themselves, whoever holds them: every emblem of an edition whose id starts
 * with a prefix. The future never fails; every problem is a {@link Listing.Failed}.
 */
public interface EmblemListApi {

    sealed interface Listing {
        /**
         * @param emblems the emblems that matched, which may be none
         * @param etag    the tag of this version of the list, to be told when it did not change
         */
        record Found(List<ApiEmblem> emblems, Optional<String> etag) implements Listing {

            public Found {
                emblems = List.copyOf(emblems);
            }
        }

        /** The list is the one the caller already has. */
        record NotModified() implements Listing {
        }

        /** The answer could not be had. The reason is for the console, never for players. */
        record Failed(String reason) implements Listing {
        }
    }

    /**
     * @param editionId the edition whose emblems are wanted
     * @param idPrefix  the start of the ids wanted
     * @param etag      the tag of the version the caller has
     */
    CompletableFuture<Listing> emblems(String editionId, String idPrefix, Optional<String> etag);
}
