/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

/**
 * Progress information for a workflow step's task.
 */
export interface TaskProgress {
    percentComplete: number;
    estimatedRemainingMillis: number;
    completedItems: number;
    totalItems: number;
}
