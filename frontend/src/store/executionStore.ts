import { create } from 'zustand';
import type { ExecutionStatus, NodeExecutionStatus, StreamEvent } from '../types';

interface ExecutionState {
  executionId: string | null;
  status: ExecutionStatus;
  nodeStatuses: Record<string, NodeExecutionStatus>;
  streamingOutput: string;
  audioUrl: string | null;
  error: string | null;
  debugDrawerOpen: boolean;

  setDebugDrawerOpen: (open: boolean) => void;
  startExecution: () => void;
  handleStreamEvent: (event: StreamEvent) => void;
  resetExecution: () => void;
}

export const useExecutionStore = create<ExecutionState>((set) => ({
  executionId: null,
  status: 'idle',
  nodeStatuses: {},
  streamingOutput: '',
  audioUrl: null,
  error: null,
  debugDrawerOpen: false,

  setDebugDrawerOpen: (open) => set({ debugDrawerOpen: open }),

  startExecution: () =>
    set({
      status: 'running',
      nodeStatuses: {},
      streamingOutput: '',
      audioUrl: null,
      error: null,
    }),

  handleStreamEvent: (event: StreamEvent) =>
    set((state) => {
      switch (event.type) {
        case 'node_start':
          return {
            nodeStatuses: {
              ...state.nodeStatuses,
              [event.nodeId!]: 'running',
            },
          };
        case 'node_complete':
          return {
            nodeStatuses: {
              ...state.nodeStatuses,
              [event.nodeId!]: 'completed',
            },
          };
        case 'token':
          return {
            streamingOutput: state.streamingOutput + (event.data as string),
          };
        case 'audio_data':
          return {
            audioUrl: (event.data as { audioUrl: string }).audioUrl,
          };
        case 'execution_complete':
          return {
            status: 'completed',
            executionId: event.executionId || state.executionId,
          };
        case 'execution_error':
          return {
            status: 'failed',
            error: event.data as string,
          };
        default:
          return {};
      }
    }),

  resetExecution: () =>
    set({
      executionId: null,
      status: 'idle',
      nodeStatuses: {},
      streamingOutput: '',
      audioUrl: null,
      error: null,
    }),
}));
