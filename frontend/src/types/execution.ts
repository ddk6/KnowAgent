export type ExecutionStatus = 'idle' | 'running' | 'completed' | 'failed';
export type NodeExecutionStatus = 'pending' | 'running' | 'completed' | 'failed';

export interface StreamEvent {
  type: 'node_start' | 'node_complete' | 'token' | 'audio_data' | 'execution_complete' | 'execution_error';
  executionId?: string;
  nodeId?: string;
  data?: unknown;
}

export interface ExecutionResult {
  executionId: string;
  status: ExecutionStatus;
  output?: Record<string, unknown>;
  audioUrl?: string;
  error?: string;
}
