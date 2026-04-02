import { useWorkflowStore } from '../../store/workflowStore';
import type {
  WorkflowNodeData,
  LLMNodeConfig,
  AudioNodeConfig,
  InputNodeConfig,
  EndNodeConfig,
} from '../../types';
import { LLM_MODELS, AUDIO_VOICES } from '../../utils/constants';
import './ConfigPanel.css';

export function ConfigPanel() {
  const { selectedNodeId, nodes, updateNodeData } = useWorkflowStore();
  const selectedNode = nodes.find((n) => n.id === selectedNodeId);

  if (!selectedNode) {
    return (
      <div className="config-panel">
        <div className="config-panel-empty">
          <p>点击节点查看配置</p>
        </div>
      </div>
    );
  }

  const { data } = selectedNode;

  const handleUpdate = (updates: Partial<WorkflowNodeData>) => {
    updateNodeData(selectedNode.id, updates);
  };

  const handleConfigUpdate = (configUpdates: Record<string, unknown>) => {
    handleUpdate({
      config: { ...data.config, ...configUpdates } as WorkflowNodeData['config'],
    });
  };

  return (
    <div className="config-panel">
      <div className="config-panel-header">
        <h3>节点配置</h3>
        <span className="config-node-id">{selectedNode.id}</span>
      </div>
      <div className="config-panel-body">
        <div className="config-field">
          <label>节点名称</label>
          <input
            type="text"
            value={data.label}
            onChange={(e) => handleUpdate({ label: e.target.value })}
          />
        </div>

        {data.nodeType === 'INPUT' && (
          <InputConfig
            config={data.config as InputNodeConfig}
            onChange={handleConfigUpdate}
          />
        )}
        {data.nodeType === 'LLM' && (
          <LLMConfig
            config={data.config as LLMNodeConfig}
            onChange={handleConfigUpdate}
          />
        )}
        {data.nodeType === 'AUDIO' && (
          <AudioConfig
            config={data.config as AudioNodeConfig}
            onChange={handleConfigUpdate}
          />
        )}
        {data.nodeType === 'END' && (
          <EndConfig
            config={data.config as EndNodeConfig}
            onChange={handleConfigUpdate}
          />
        )}
      </div>
      <div className="config-panel-footer">
        <button className="btn-save" onClick={() => alert('配置已保存')}>
          保存配置
        </button>
      </div>
    </div>
  );
}

function InputConfig({
  config,
  onChange,
}: {
  config: InputNodeConfig;
  onChange: (v: Record<string, unknown>) => void;
}) {
  return (
    <>
      <div className="config-field">
        <label>占位文本</label>
        <input
          type="text"
          value={config.placeholder || ''}
          onChange={(e) => onChange({ placeholder: e.target.value })}
        />
      </div>
      <div className="config-field">
        <label>默认值</label>
        <textarea
          rows={3}
          value={config.defaultValue || ''}
          onChange={(e) => onChange({ defaultValue: e.target.value })}
        />
      </div>
    </>
  );
}

function LLMConfig({
  config,
  onChange,
}: {
  config: LLMNodeConfig;
  onChange: (v: Record<string, unknown>) => void;
}) {
  const models = LLM_MODELS[config.providerType] || [];
  return (
    <>
      <div className="config-field">
        <label>模型提供商</label>
        <select
          value={config.providerType}
          onChange={(e) => onChange({ providerType: e.target.value })}
        >
          <option value="DEEPSEEK">DeepSeek</option>
          <option value="QWEN">通义千问</option>
          <option value="OPENAI">OpenAI</option>
        </select>
      </div>
      <div className="config-field">
        <label>模型</label>
        <select
          value={config.model}
          onChange={(e) => onChange({ model: e.target.value })}
        >
          {models.map((m) => (
            <option key={m.value} value={m.value}>
              {m.label}
            </option>
          ))}
        </select>
      </div>
      <div className="config-field">
        <label>温度 ({config.temperature})</label>
        <input
          type="range"
          min="0"
          max="2"
          step="0.1"
          value={config.temperature}
          onChange={(e) => onChange({ temperature: parseFloat(e.target.value) })}
        />
      </div>
      <div className="config-field">
        <label>最大 Token</label>
        <input
          type="number"
          value={config.maxTokens || 2048}
          onChange={(e) => onChange({ maxTokens: parseInt(e.target.value) })}
        />
      </div>
      <div className="config-field">
        <label>系统提示词</label>
        <textarea
          rows={4}
          value={config.systemPrompt || ''}
          onChange={(e) => onChange({ systemPrompt: e.target.value })}
          placeholder="设置 AI 的角色和行为..."
        />
      </div>
      <div className="config-field checkbox-field">
        <label>
          <input
            type="checkbox"
            checked={config.stream}
            onChange={(e) => onChange({ stream: e.target.checked })}
          />
          启用流式输出
        </label>
      </div>
    </>
  );
}

function AudioConfig({
  config,
  onChange,
}: {
  config: AudioNodeConfig;
  onChange: (v: Record<string, unknown>) => void;
}) {
  const voices = AUDIO_VOICES[config.providerType] || [];
  return (
    <>
      <div className="config-field">
        <label>语音服务</label>
        <select
          value={config.providerType}
          onChange={(e) => onChange({ providerType: e.target.value })}
        >
          <option value="MINIMAX">MiniMax Speech-02</option>
          <option value="QWEN_TTS">Qwen TTS Flash</option>
        </select>
      </div>
      <div className="config-field">
        <label>语音角色</label>
        <select
          value={config.voiceId || ''}
          onChange={(e) => onChange({ voiceId: e.target.value })}
        >
          {voices.map((v) => (
            <option key={v.value} value={v.value}>
              {v.label}
            </option>
          ))}
        </select>
      </div>
      <div className="config-field">
        <label>语速 ({config.speed || 1.0})</label>
        <input
          type="range"
          min="0.5"
          max="2.0"
          step="0.1"
          value={config.speed || 1.0}
          onChange={(e) => onChange({ speed: parseFloat(e.target.value) })}
        />
      </div>
      <div className="config-field">
        <label>输出格式</label>
        <select
          value={config.outputFormat || 'mp3'}
          onChange={(e) => onChange({ outputFormat: e.target.value })}
        >
          <option value="mp3">MP3</option>
          <option value="wav">WAV</option>
        </select>
      </div>
    </>
  );
}

function EndConfig({
  config,
  onChange,
}: {
  config: EndNodeConfig;
  onChange: (v: Record<string, unknown>) => void;
}) {
  return (
    <div className="config-field">
      <label>输出类型</label>
      <select
        value={config.outputType}
        onChange={(e) => onChange({ outputType: e.target.value })}
      >
        <option value="text">仅文本</option>
        <option value="audio">仅音频</option>
        <option value="both">文本+音频</option>
      </select>
    </div>
  );
}
