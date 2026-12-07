package dev.nyawit.feature.settings

import dev.nyawit.domain.apps.searchApps
import dev.nyawit.core.ui.mvi.Transition

/** The search screen's decisions, pure. */
fun reduceSearch(
    state: SearchState,
    intent: SearchIntent,
): Transition<SearchState, SearchEffect> = when (intent) {
    SearchIntent.Started, SearchIntent.Stopped -> Transition(state)

    is SearchIntent.QueryChanged -> Transition(
        state.copy(query = intent.query, results = searchApps(state.apps, intent.query)),
    )

    is SearchIntent.AppsChanged -> Transition(
        state.copy(apps = intent.apps, results = searchApps(intent.apps, state.query)),
    )

    is SearchIntent.AppClicked -> {
        val app = state.results.firstOrNull { it.key == intent.key }
        if (app == null) Transition(state) else Transition(state, SearchEffect.OpenApp(app))
    }
}
